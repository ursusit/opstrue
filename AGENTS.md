# AGENTS.md

Guidance for AI coding agents working in the opstrue substrate repository. It is an index: each
statement below is detailed in the document it points to.

## What this is

`io.github.opstrue:true-core` and `true-contract` (0.2.0) are the shared Java 8 artifacts of the
True product family. They stay thin: only code that several products need and that rarely changes.
See `README.md` and `ADOPTED-ROSTER.md`.

## Commands

```bash
mvn clean verify             # JDK 8; the contract tests plus the animal-sniffer java18 signature check
bash scripts/gate.sh         # admission gate; --selftest injects one violation per check (needs a clean tree)
mvn -Prelease clean install  # sources and javadoc jars; GPG signing once a key is configured
```

## Rules

- No reference to any product package, no servlet API, only JDK, slf4j and optional spring imports,
  and sources equal `roster.txt` (`scripts/gate.sh`).
- The public signature of an admitted class only grows: adding is a minor version, changing is a
  major version with a `CHANGELOG.md` entry.
- A product-specific need goes into the product first; promote a class only when a second consumer
  appears.
- Publishing steps and the owner decisions still open: `RELEASE-CHECKLIST.md`.

## Committing

One change per commit, `type(scope): summary`, English imperative, with the repository-level
`noreply` identity.

## Internal documents

The ecosystem-level blueprint, plan, issue register, benchmark and red lines live in the private
TrueDocs repository, checked out as the sibling directory `../TrueDocs`.
