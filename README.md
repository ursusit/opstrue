# opstrue substrate

Generation-neutral Java substrate shared by the sibling products of the XxxTrue
operations/observability line (LogTrue, AlarmTrue, and later peers). Products are peers:
nothing here lives under a product namespace, and no product name appears in a package path.

## Artifacts

| Coordinate | Contents | Hard dependencies |
|---|---|---|
| `io.github.opstrue:true-core:0.2.0` | 36 classes: lifecycle, timing, concurrent/retry, event, registry, struct, regexp, id, annotation, util (+ `spring.support.SpringContextHolder`) | `slf4j-api`; `spring-context` is `<optional>` |
| `io.github.opstrue:true-contract:0.2.0` | 5 classes: `CommonEnum`, `EnumDelegate`, `Enums`, `RestActionException(s)` | `true-core` |

Bytecode target is Java 8, so the same jar serves a Spring Boot 2 product and a Spring Boot 4
product. Anything that needs a servlet API is deliberately **not** here.

## What may enter

`ADOPTED-ROSTER.md` states the rules and lists every accepted class. In short:

1. no reference to any product package;
2. no product vocabulary in a name (`log`, `center`, `stream`, `syslog`, `grok`, `agent`, `kafka`, `redis`);
3. at least three real call sites, or a genuine dependency of an accepted class;
4. JDK-only; framework-bound code stays with the product that needs that framework generation;
5. product contracts never enter — response envelopes, paging DTOs, serializers, audit
   implementations are product-owned.

Rules 3 and 5 have already rejected code that looked tempting: `RestRespBody` (LogTrue's
10-field envelope), the whole `paging` package, `contract.json` (Jackson 2 bound), all of
`true-audit` (zero product call sites above 10, 38 of 57 classes only reference each other),
and `Collects.diff` (two identical collections still report `hasDifference() == true`).

## Build

```bash
mvn clean install          # 19 contract tests
bash scripts/gate.sh       # admission gate
bash scripts/gate.sh --selftest   # proves the gate reports red, not just green
```

## Status

Version 0.2.0 is the first cut carved out of LogTrue's old `io.github.logtrue.commons:true-*:0.1.0`
modules. Those coordinates were never published to Maven Central (`numFound: 0`), so the move
breaks no external consumer. Development stays local for now; the remote repository, the
`opstrue` GitHub org registration, and the verbatim Apache-2.0 `LICENSE` file are pending an
explicit go-ahead.
