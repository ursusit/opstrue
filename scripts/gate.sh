#!/usr/bin/env bash
# Family substrate admission gate. Run from the project root.
# Every check is negative-testable on its own; ./scripts/gate.sh --selftest drives each one to FAIL.
set -uo pipefail
cd "$(dirname "$0")/.." || exit 2

fail=0
report() {
  if [ "$2" -eq 0 ]; then echo "PASS  $1"; else echo "FAIL  $1"; fail=1; fi
}

check_all() {
  # 1. no product namespace may be referenced from the family artifacts
  n=$(grep -rn 'io\.github\.logtrue' --include='*.java' true-core/src true-contract/src 2>/dev/null | wc -l)
  report "zero references to any product package (found $n)" "$([ "$n" -eq 0 ] && echo 0 || echo 1)"

  # 2. no servlet API at any generation
  n=$(grep -rlE 'javax\.servlet|jakarta\.servlet' --include='*.java' true-core/src true-contract/src 2>/dev/null | wc -l)
  report "zero servlet-bound classes (found $n)" "$([ "$n" -eq 0 ] && echo 0 || echo 1)"

  # 3. only JDK + slf4j + optional spring may be imported
  bad=$(grep -rhoE '^import (static )?[a-z0-9.]+' --include='*.java' true-core/src/main true-contract/src/main 2>/dev/null \
        | sed 's/^import \(static \)\?//' \
        | awk -F. '{ if ($1=="io" && $2=="github") print $1"."$2"."$3; else print $1"."$2 }' | sort -u \
        | grep -vE '^(java\.util|java\.lang|java\.io|java\.nio|java\.beans|org\.slf4j|org\.springframework|io\.github\.opstrue)$' | wc -l)
  report "no undeclared third-party import group (found $bad)" "$([ "$bad" -eq 0 ] && echo 0 || echo 1)"

  # 4. sources must match the accepted roster exactly
  cur=$(find true-core/src/main true-contract/src/main -name '*.java' \
        | sed 's#.*/opstrue/##; s#\.java$##; s#/#.#g' | sort)
  want=$(sort roster.txt)
  if [ "$cur" = "$want" ]; then rc=0; else rc=1; fi
  report "sources equal ADOPTED roster ($(echo "$cur" | wc -l) files vs $(wc -l < roster.txt) listed)" "$rc"

  # 5. no product-branded provenance in a family artifact
  n=$(grep -rniE 'logtrue|logsrv' --include='*.java' --include='*.xml' true-core true-contract pom.xml 2>/dev/null \
      | grep -v '/target/' | wc -l)
  report "no product branding in sources or poms (found $n)" "$([ "$n" -eq 0 ] && echo 0 || echo 1)"

  # 6. published poms must resolve without a product build
  n=$(grep -c 'io.github.logtrue' true-core/pom.xml true-contract/pom.xml pom.xml | grep -v ':0' | wc -l)
  report "poms independent of the product reactor (offenders $n)" "$([ "$n" -eq 0 ] && echo 0 || echo 1)"
}

if [ "${1:-}" = "--selftest" ]; then
  # One violation at a time. A check that stays green on a violation it owns is blind, so every
  # check below is driven to FAIL by itself before the selftest passes.
  canary_dir=true-core/src/main/java/io/github/opstrue/gatecanary
  pom_backup=$(mktemp)
  trap 'rm -rf "$canary_dir"; cp "$pom_backup" true-core/pom.xml; rm -f "$pom_backup"' EXIT
  cp true-core/pom.xml "$pom_backup"

  blind=0
  restore() { rm -rf "$canary_dir"; cp "$pom_backup" true-core/pom.xml; }
  expect_fail() {  # $1 = start of the FAIL label the injected violation must produce
    out=$(check_all 2>&1)
    if echo "$out" | grep -q "^FAIL  $1"; then
      echo "SELFTEST PASS - '$1' caught its injected violation"
    else
      echo "SELFTEST FAIL - '$1' is blind; it accepted its injected violation"
      echo "$out" | sed 's/^/    /'
      blind=1
    fi
  }
  case_source() {  # $1 = canary source text, $2.. = labels that must go FAIL
    mkdir -p "$canary_dir"
    printf '%s\n' "$1" > "$canary_dir/Canary.java"
    shift
    for label in "$@"; do expect_fail "$label"; done
    restore
  }

  if check_all 2>&1 | grep -q '^FAIL'; then
    echo "SELFTEST FAIL - the tree is already red; a clean tree is the precondition"
    exit 1
  fi

  case_source '// not in the roster, nothing else wrong with it' \
    "sources equal ADOPTED roster"
  case_source 'import io.github.logtrue.model.Canary;' \
    "zero references to any product package" "no product branding in sources or poms"
  case_source 'import javax.servlet.Filter;' \
    "zero servlet-bound classes"
  case_source 'import org.apache.commons.io.IOUtils;' \
    "no undeclared third-party import group"
  case_source '// the word logtrue in a comment is still product branding' \
    "no product branding in sources or poms"
  # a product coordinate in a published pom is caught twice on purpose: as branding and as a
  # pom that would make consumers resolve the product reactor
  echo '<!-- io.github.logtrue -->' >> true-core/pom.xml
  expect_fail "poms independent of the product reactor"
  expect_fail "no product branding in sources or poms"
  restore

  if [ "$blind" -eq 0 ]; then echo "SELFTEST PASSED"; else echo "SELFTEST FAILED"; fi
  exit "$blind"
fi

check_all
if [ "$fail" -ne 0 ]; then
  echo "GATE FAILED"
  exit 1
fi
echo "GATE PASSED"
