#!/usr/bin/env bash
# Family substrate admission gate. Run from the project root.
# Every check is negative-testable; use ./scripts/gate.sh --selftest to prove it reports red.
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
  canary=true-core/src/main/java/io/github/opstrue/gatecanary
  mkdir -p "$canary"
  printf 'package io.github.opstrue.gatecanary;\nimport io.github.logtrue.model.Canary;\nimport javax.servlet.Filter;\npublic class Canary implements Filter {}\n' > "$canary/Canary.java"
  out=$(check_all 2>&1)
  rm -rf "$canary"
  if echo "$out" | grep -q '^FAIL'; then
    echo "SELFTEST PASS - gate caught the injected violation:"
    echo "$out" | grep '^FAIL'
    trap - EXIT
    exit 0
  fi
  echo "SELFTEST FAIL - gate is blind; it accepted an injected violation"
  exit 1
fi

check_all
if [ "$fail" -ne 0 ]; then
  echo "GATE FAILED"
  exit 1
fi
echo "GATE PASSED"
