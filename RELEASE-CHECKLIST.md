# Release checklist — opstrue substrate

Nothing here has been executed. Publishing turns an internal refactor into an external
contract, so each item below needs an explicit decision and, for the irreversible ones, an
action by the project owner.

## Done locally

- [x] Sources split by admission rules; roster in `roster.txt`, rationale in `ADOPTED-ROSTER.md`
- [x] `mvn clean install` green with 19 contract tests
- [x] POMs self-contained: no product parent, versions inline, `spring-context` optional
- [x] Gate `scripts/gate.sh` passes, and `--selftest` proves it fails on an injected violation
- [x] `LICENSE` — canonical Apache-2.0 text, 11,358 bytes, fetched from apache.org
- [x] `CHANGELOG.md` for 0.2.0, including what was deliberately excluded and why
- [x] Local git history initialized; **no remote configured, nothing pushed**

## Blocked on a human decision

1. **Namespace ownership.** `io.github.opstrue` requires Maven Central to verify a GitHub
   account/org named `opstrue`. Availability was checked on 2026-12-13
   (`api.github.com/users/opstrue` → 404, `search.maven.org` `g:"io.github.opstrue"` → numFound 0).
   That proves "not taken then", not "safe to claim".
2. **Clearance.** Trademark, domain and app-store name search has **not** been done for
   `opstrue` or `AlarmTrue`. Required before any public announcement.
3. **Repository creation and push.** Needs approval; decide whether the substrate is its own
   repo or lives in a monorepo with future peers (the ecosystem blueprint allows upgrading to a
   single-repo family later).
4. **Signing key.** The `release` profile runs `maven-gpg-plugin`; it requires a key pair and a
   Central Portal token that do not exist on this machine.
5. **The `scm`/`url` values in the root pom** point at the intended home and must be corrected if
   the org or repo name changes. Publishing with a dead URL fails Central's validation anyway.

## Before the first `mvn -Prelease deploy`

- [ ] `bash scripts/gate.sh && bash scripts/gate.sh --selftest`
- [ ] `mvn -Prelease clean install` produces sources and javadoc jars
- [ ] Bytecode still Java 8: `javap -verbose` on any class shows `major version: 52`
- [ ] Grep the whole tree for machine paths, product names and personal data
      (absolute developer-machine paths, personal accounts, internal hostnames) — the sources
      must be publishable as-is
- [ ] Re-check that `ADOPTED-ROSTER.md` still matches `roster.txt` after any class moves

## Versioning discipline going forward

- Adding a class or method: minor version.
- Changing a public signature: major version, with a migration note in `CHANGELOG.md`.
- A product-specific need never justifies editing a family class; put it in the product first,
  and promote only when a second consumer appears.
