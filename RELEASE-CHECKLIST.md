# Release checklist — opstrue substrate

Publishing turns an internal refactor into an external contract, so each item below needs an
explicit decision and, for the irreversible ones, an action by the project owner.

## Done locally

- [x] Sources split by admission rules; roster in `roster.txt`, rationale in `ADOPTED-ROSTER.md`
- [x] `mvn clean verify` green with 19 contract tests on JDK 8, with Maven 3.8.8 and 3.9.16
- [x] POMs self-contained: no product parent, versions inline, `spring-context` optional
- [x] Gate `scripts/gate.sh` passes; `--selftest` injects one violation at a time and drives
      every check to FAIL on the violation it owns (2026-12-14)
- [x] Java 8 API guard: animal-sniffer `check` against the `java18` signature, bound to `verify`.
      Proven breakable on 2026-12-14 — a class calling `List.of(...)` built with JDK 17 fails with
      `Undefined reference: java.util.List java.util.List.of(Object)`; with the check skipped the
      same build succeeds and emits a class file of major version 52, i.e. a Java-8-looking jar
      that would fail at runtime on Java 8
- [x] `LICENSE` — canonical Apache-2.0 text, 11,358 bytes, fetched from apache.org
- [x] `CHANGELOG.md` for 0.2.0, including what was deliberately excluded and why
- [x] Remote repository `https://github.com/ursusit/opstrue` created by the owner on 2026-12-14
- [x] Full-history privacy scan before the first push (2026-12-14): brand identifiers, private
      IPs, local paths, credentials and personal e-mail addresses — 0 hits across every blob and
      commit message; commit identity is a `noreply` address

## Blocked on a human decision

1. **Namespace ownership.** `io.github.opstrue` requires Maven Central to verify a GitHub
   account/org named `opstrue`. Availability was checked on 2026-12-13
   (`api.github.com/users/opstrue` → 404, `search.maven.org` `g:"io.github.opstrue"` → numFound 0).
   That proves "not taken then", not "safe to claim". The repository currently lives under a
   personal account, which cannot verify this namespace.
2. **Clearance.** Trademark, domain and app-store name search has **not** been done for
   `opstrue` or `AlarmTrue`. Required before any public announcement.
3. **Signing key.** The `release` profile runs `maven-gpg-plugin`; it requires a key pair and a
   Central Portal token that do not exist on this machine.

## Before the first `mvn -Prelease deploy`

- [ ] `bash scripts/gate.sh && bash scripts/gate.sh --selftest`
- [ ] `mvn -Prelease clean install` produces sources and javadoc jars
- [ ] Bytecode still Java 8: `javap -verbose` on any class shows `major version: 52`
- [ ] Re-run the full-history privacy scan on every commit added since 2026-12-14 — the sources
      must be publishable as-is
- [ ] Re-check that `ADOPTED-ROSTER.md` still matches `roster.txt` after any class moves

## Versioning discipline going forward

- Adding a class or method: minor version.
- Changing a public signature: major version, with a migration note in `CHANGELOG.md`.
- A product-specific need never justifies editing a family class; put it in the product first,
  and promote only when a second consumer appears.
