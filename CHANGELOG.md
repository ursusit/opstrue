# Changelog

All notable changes to the opstrue substrate are documented here. Versions follow
semantic versioning; published artifacts are consumed by products, so public signatures
are additive-only within a major line.

## 0.2.0

First cut published under the family namespace. Carved out of LogTrue's former
`io.github.logtrue.commons:true-{core,contract,audit}:0.1.0`, after measuring every class
against the admission rules in `ADOPTED-ROSTER.md`.

### Added

- `io.github.opstrue:true-core:0.2.0` — 36 classes across `core.annotation`, `core.concurrent`,
  `core.event`, `core.function`, `core.id`, `core.lifecycle`, `core.regexp`, `core.registry`,
  `core.struct`, `core.timing`, `core.util`, plus `spring.support.SpringContextHolder`.
- `io.github.opstrue:true-contract:0.2.0` — 5 classes: `contract.enums.{CommonEnum, EnumDelegate, Enums}`
  and `contract.rest.support.{RestActionException, RestActionExceptions}`.
- POMs declare their own dependency versions (`slf4j-api` 1.7.36, `spring-context` 5.3.39 as
  `<optional>`, `junit` 4.13.2 for tests) and inherit nothing from any product build, so a
  consumer never has to resolve a product reactor to build against these jars.
- `scripts/gate.sh` — admission gate with a `--selftest` mode that injects one violation at a
  time and requires every check to go red on the violation it owns.
- animal-sniffer `check` against the `java18` signature, bound to `verify`: `source/target 1.8`
  alone lets a build on a newer JDK reference APIs that do not exist on Java 8.
- Contract tests (19) pinning the behaviour other products rely on: backoff unit normalisation,
  the negative "do not retry" sentinel, sleep cap, pipeline/holder/multi-key semantics,
  UUID form, template substitution, regexp facade, and the enum code/name/display-text model.

### Not included (deliberate)

- Any servlet-bound class. The former `true-contract`/`true-audit` web layers stay with LogTrue.
- Product contracts: the 10-field REST envelope, paging request/result DTOs, the Jackson 2 JSON
  facade and enum serializers.
- `true-audit` as a family artifact: no class had more than 10 product call sites, and 38 of 57
  were only referenced from inside their own artifact.
- `Collects.diff` / `CollectionDiffResult`: two identical collections still report
  `hasDifference() == true` because "present on both sides" lands in both the `updates` and
  `equals` buckets. Needs a redesign before re-admission.

### Compatibility

Bytecode target is Java 8. `spring-context` is optional: consumers on Spring 5, 6 or 7 that use
`SpringContextHolder` bring their own version, and consumers that never touch it inherit nothing.
