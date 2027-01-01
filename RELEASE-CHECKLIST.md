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

1. **Namespace verification.** `io.github.opstrue` requires Maven Central to verify ownership of a
   GitHub organization named `opstrue`. The organization exists (checked on 2027-01-01:
   `api.github.com/orgs/opstrue` answers 200; on 2026-12-13 it did not exist and
   `search.maven.org` `g:"io.github.opstrue"` returned 0 artifacts). Still open: the repository
   lives under a personal account, and no Central Portal account or namespace verification exists
   yet. Decide whether to transfer the repository to the organization, then verify the namespace.
2. **Clearance.** Trademark, domain and app-store name search has **not** been done for
   `opstrue` or `AlarmTrue`. Required before any public announcement.
3. **Signing key.** The `release` profile runs `maven-gpg-plugin`; it requires a key pair and a
   Central Portal token that do not exist on this machine.

## Publishing to Maven Central (first release)

1. **POM metadata complete:** `name`, `description`, `url`, `licenses`, `developers` and `scm` on
   every published artifact. `developers` carries the open-source identity only.
2. **Sources and javadoc jars** come from the `release` profile (`maven-source-plugin`,
   `maven-javadoc-plugin`; on JDK 8 set `<doclint>none</doclint>` if javadoc lint fails).
3. **GPG:** generate a key pair, publish the public key to a keyserver, keep `maven-gpg-plugin`
   bound to `sign`. The passphrase is supplied at release time and never written to the repository.
4. **Central Portal:** create the account, verify the `io.github.opstrue` namespace, generate a
   user token, and add a `<server>` entry to `settings.xml` whose credentials come from the
   environment, not from a file in the repository.
5. **Publishing plugin:** `central-publishing-maven-plugin` with `<extensions>true</extensions>`.
   Check its current version before the first use; the 0.6.0 noted in 2026-11 may be outdated.
6. **Deploy:** `mvn -Prelease clean deploy`. The artifacts land in the *staged* state; press
   Publish in the Portal, after which they resolve everywhere within about half an hour. Later
   versions under the same namespace deploy without the verification step.
7. **An internal repository** (Nexus OSS or similar) is optional and only worth setting up when a
   second developer machine needs the artifacts before they are on Maven Central.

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
