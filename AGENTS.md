# Judo JQL IDE Eclipse - Project Documentation

## Project Overview


**Repository:** BlackBeltTechnology/judo-jql-ide-eclipse
**License:** Eclipse Public License 2.0 (EPL-2.0)
**Java Version:** 21
**Build System:** Maven 3.5.4+ with Tycho 4.0.13 (Eclipse plugin build)

1. Provides Eclipse IDE integration for the JUDO Query Language (JQL) — an Xtext-based DSL for querying JUDO entity models
2. Embeds a JQL text editor inside Sirius visual modeling diagrams via EEF custom widgets
3. Delivers content assist (code completion) for JQL expressions including features, functions, enums, and qualified names from the ESM metamodel
4. Validates JQL expressions using both Xtext-based validators and Epsilon EVL constraint scripts
5. Packages the plugin as a P2 update site for installation into any Eclipse IDE

## Code Instructions

1. First think through the problem, read the codebase for relevant files.
2. Before you make any major changes, check in with me and I will verify the plan.
3. Please every step of the way just give me a high level explanation of what changes you made.
4. Make every task and code change you do as simple as possible. We want to avoid making any massive or complex changes. Every change should impact as little code as possible. Everything is about simplicity.
5. Maintain a documentation file that describes how the architecture of the app works inside and out.
6. Never speculate about code you have not opened. If the user references a specific file, you MUST read the file before answering. Make sure to investigate and read relevant files BEFORE answering questions about the codebase. Never make any claims about code before investigating unless you are certain of the correct answer - give grounded and hallucination-free answers.
7. For implementation use TDD (Test-Driven Development): write or update tests first to define the expected behaviour, verify they fail, then write the minimal implementation to make them pass.
8. Use DRY (Don't Repeat Yourself): extract reusable logic into separate classes, utilities, or components. If the same pattern appears in multiple places, refactor it into a shared helper.

## Directory Structure

```
judo-jql-ide-eclipse/
├── sirius/                    # Main Eclipse plugin (OSGi bundle)
│   ├── META-INF/MANIFEST.MF   # Bundle manifest with all OSGi dependencies
│   ├── plugin.xml              # Eclipse extension point registrations
│   └── src/main/java/          # Java source code
├── feature/                   # Eclipse feature (for P2 installation)
│   └── feature.xml
├── site/                      # P2 Update Site repository
│   └── category.xml
├── test/                      # JUnit 5 integration tests
│   └── src/test/java/
├── .mvn/                      # Maven wrapper configuration
├── .github/workflows/         # GitHub Actions CI/CD
├── logback-test.xml           # Shared test logging configuration
└── pom.xml                    # Parent POM with Tycho build
```

## Core Modules

### Plugin Layer

| Module | Type | Purpose |
|--------|------|---------|
| `sirius/` | eclipse-plugin | Main JQL editor plugin: Xtext editor embedded in Sirius, content assist providers, JQL validators, EEF property widgets, Guice DI modules |

### Packaging Layer

| Module | Type | Purpose |
|--------|------|---------|
| `feature/` | eclipse-feature | Eclipse feature wrapping the sirius plugin for P2 installation |
| `site/` | eclipse-repository | P2 update site aggregating the feature and all referenced plugin sites |

### Test Layer

| Module | Type | Purpose |
|--------|------|---------|
| `test/` | jar | JUnit 5 tests validating JQL expressions against the Northwind ESM model using Epsilon validators |

## Technology Stack

### Core Technologies
- **Java 21** — language level for all modules
- **Xtext 2.39.0** — DSL framework providing JQL grammar, parser, and editor infrastructure
- **Eclipse Sirius** — visual modeling framework; this plugin embeds JQL editors in Sirius diagrams
- **Eclipse EEF** — properties view framework; JQL expressions are edited via EEF custom widgets
- **Eclipse EMF/Ecore** — metamodel framework underlying all JUDO models
- **Epsilon Runtime** — model management framework; EVL (Epsilon Validation Language) scripts validate JQL against ESM models
- **Google Guice 5.1** — dependency injection for wiring validators, proposal providers, and UI components

### JUDO Metamodel Dependencies
- **judo-meta-jql** — JQL grammar and Xtext language infrastructure
- **judo-meta-esm** — Entity Service Model (the domain model JQL queries against)
- **judo-meta-expression** — Expression metamodel (AST for validated JQL expressions)
- **judo-meta-expression-esm** — ESM adapter for the expression model
- **judo-meta-measure** — Measure/unit metamodel

### Build & Quality
- **Maven 3.5.4+** with Maven wrapper (`./mvnw`)
- **Tycho 4.0.13** — Maven plugin for building Eclipse plugins, features, and P2 sites
- **JUnit 5** (Jupiter 5.7.1) — testing framework
- **JaCoCo 0.8.16** — code coverage
- **Flatten Maven Plugin** — CI-friendly `${revision}` version resolution
- **Logback 1.5.12** / SLF4J 2.0.16 — logging

## Build Commands

```bash
# Full build (compile, test, package P2 site)
./mvnw clean install

# Run tests only
./mvnw clean test

# Run a single test class
./mvnw test -pl test -Dtest=NorthwindEsmModelTest

# Update target definition versions (after dependency version bumps)
mvn clean install -P update-target-versions -f targetdefinition/pom.xml

# Update site category versions
mvn clean install -P update-category-versions -f site/pom.xml
```

### Maven Profiles

| Profile | Purpose |
|---------|---------|
| `modules` | Active by default. Includes all submodules (sirius, feature, site, test) |
| `sign-artifacts` | GPG-signs all artifacts for release |
| `release-dummy` | Deploys to `/tmp` for local testing |
| `release-judong` | Deploys to JudoNG Nexus repository |
| `release-central` | Deploys to Maven Central via Sonatype OSSRH |
| `generate-github-asciidoc-diagrams` | Generates diagram images from AsciiDoc |
| `update-source-code-license` | Updates EPL v2 license headers in source files |

## Key Configuration Files

| File | Purpose |
|------|---------|
| `pom.xml` | Parent POM: Tycho build config, P2 repository declarations, dependency management, profiles |
| `sirius/META-INF/MANIFEST.MF` | OSGi bundle manifest: 42 Require-Bundle entries, Import/Export-Package declarations |
| `sirius/plugin.xml` | Eclipse extension points: EEF lifecycle manager, Model Tree editor, Epsilon EVL validator |
| `feature/feature.xml` | Eclipse feature definition with required plugin dependencies |
| `site/category.xml` | P2 update site category definition |
| `.mvn/jvm.config` | JVM args for Maven: 1-2GB heap, Java module opens for reflection |
| `.mvn/maven.config` | Disables P2 mirrors for Tycho builds |
| `logback-test.xml` | Shared test logging config (INFO level, console appender) |

## Development Environment

**Required:**
- Java 21 JDK (Azul Zulu recommended)
- Maven 3.5.4+ (or use `./mvnw`)
- BlackBelt Nexus repository credentials in `~/.m2/settings.xml`

**For Eclipse development:**
- m2e (Maven integration)
- Epsilon (model management)
- Eclipse Modeling Tools (EMF, Sirius)
- Xtext/Xtend (for MWE2 code generation workflows)

## Git Workflow

- **Main Branch:** `develop`
- **Release Branch:** `master` (contains latest released version)
- **Versioning:** `1.1.0-SNAPSHOT` (Maven) / `1.1.0.qualifier` (Eclipse)
- **Branching Model:** GitFlow — see [CI Flow documentation](.github/CIFLOW.md)
- **Commit Rule:** Every commit must reference a JIRA ticket (`JNG-xxx`)
- **CI:** GitHub Actions (build on push to develop, PR validation, automated releases)

## Important Notes

1. **Tycho builds are different from standard Maven** — dependencies are resolved from MANIFEST.MF (OSGi), not pom.xml. The pom.xml declares P2 repositories where OSGi bundles are found.
2. **Version policy**: Maven `-SNAPSHOT` maps to Eclipse `.qualifier`. Tycho handles the mapping automatically. CI builds encode branch and commit info in the qualifier.
3. **Lombok is NOT supported** in Eclipse plugin modules due to Tycho limitations — all code must be pre-generated.
4. **P2 repository URLs contain version numbers** — when dependency versions change, run the update-target-versions and update-category-versions profiles.
5. **JVM config** in `.mvn/jvm.config` opens Java module internals (java.base) for reflection, required by the EMF/Epsilon runtime.
6. **Content assist providers** follow a collector pattern: `ProposalCollector<T>` implementations (`FeatureProposalCollector`, `FunctionProposalCollector`, `NamespaceElementProposalCollector`) gather proposals from the ESM model.
7. **Guice injector** is created in `Activator.start()` by mixing `SiriusJqlDslRuntimeModule` + `SharedStateModule` + `SiriusJqlDslUiModule`.
8. **Split package `org.eclipse.core.runtime` + jar signing** — `test/` runs on a flat surefire classpath, so `equinox.common`, `core.runtime`, `equinox.registry` must carry the SAME Eclipse signing cert, else `SecurityException: signer information does not match`. Root `pom.xml` `target-platform-configuration` filter pins `org.eclipse.equinox.common` to `[3.20.0,3.20.1)` (epp-commons release; epsilon-runtime site ships newer 3.20.300 with new cert). `test/pom.xml` excludes Maven Central `org.eclipse.platform:org.eclipse.equinox.common` (via xtext). When bumping epp-commons to a new Eclipse release, move the filter range with it.

## Related Documentation

- [README](README.md) — Project overview, architecture diagrams, build instructions
- [Contributing Guide](CONTRIBUTING.md) — Development setup and PR guidelines
- [CI Flow](.github/CIFLOW.md) — Branch strategy, version numbering, GitHub Actions workflows

<!-- dox-doctrine -->
## Documentation Update Protocol (WRITE discipline)

Per-directory `AGENTS.md` files form a tree. Each directory `AGENTS.md` is the
per-file record for the files in that directory. This module-root `AGENTS.md`
holds doctrine + architecture pointers only — never a per-file index.

**Keep the root lean.** This file loads into every agent turn — every byte costs
tokens on every turn. A verbose root file buries the rules the model must follow
(signal dilution) and measurably degrades adherence; a lean file keeps doctrine
salient. Default assumption: your update does NOT belong in the root — route it
by the table below.

**Route every doc update by kind:**

| Kind of update | Goes in |
|---|---|
| New file in a directory, or its per-file detail / change history | Nearest directory `AGENTS.md`. Add a `` | `<basename>` | <purpose> | `` row, path-alphabetical. |
| Data flow, protocol, architecture rationale | `docs/architecture.md` or a `docs/<topic>.md` |
| End-user / developer setup | `README.md` |
| Cross-cutting rule every agent needs every turn (rare) | this module-root `AGENTS.md` |

**Read before editing (chain walk).** Before editing a file, read the nearest
`AGENTS.md` chain root→leaf so you know the file's recorded purpose, contracts,
and change history. Do not edit blind.

**Update after editing (closeout pass).** After changing a file, update its row
in the nearest directory `AGENTS.md`: find the file's row, update its purpose in
place; if absent, add it in path-alphabetical order. New directory → scaffold
its `AGENTS.md`. One row per file. The purpose carries a one-line summary, key
exported symbols, contracts/invariants, and `See change: <id>` history.

**Row style (caveman).** Short declarative fragments. Drop articles. Subject →
verb → object, present tense. One fact per row. Prefer concrete tokens (paths,
symbols, env vars) over prose. Keep identifiers verbatim.

**Size rule — split an over-large directory `AGENTS.md` file-based.** pi
auto-injects a directory `AGENTS.md` on every turn when cwd sits at/below it, so
an over-large directory `AGENTS.md` is not supported. Split it file-based: a row
exceeding the length threshold promotes to a per-file `<File>.AGENTS.md`
sidecar carrying that file's full detail (including every `See change:`). The
sidecar is pull-only — its name is not `AGENTS.md`, so pi never auto-injects it
— yet it stays search-indexed (`agents` doc_type). The directory `AGENTS.md`
keeps a one-line summary plus a `→ see `<File>.AGENTS.md`` pointer. Rows within
the threshold stay verbatim (lossless).

## Finding docs (READ discipline)

`kb_*` tools are faster and cheaper than raw search — they return a one-line
purpose + key exports per file, not raw bytes. **This fires on the ACTION, not
the intent** — before you `grep`/`rg` for a symbol, `cat`/read a file to learn
what it does, or chase an import, the kb call goes first. It fires **even
mid-task when you already know the file**; knowing the file does not exempt you.
When your reflex is the left column, run the right column instead:

| You're about to… | Do this FIRST instead |
|---|---|
| `grep -rn "SymbolName" src/` — find where a fn / type / const lives | `kb_search --doc-type agents "SymbolName"` — tree indexes key exports per file |
| `grep -rn "feature\|topic" src/` — how does X work / where's X handled | `kb_search "feature topic"` |
| `cat` / read a file just to learn its purpose before editing | `kb agents <path>` — one-line purpose + exports + change history |
| chase imports / callers across files | `kb_neighbors <path\|heading>` |
| read one doc section in full | `kb_get <path> <section>` |

**Fall-through (explicit):** if the kb call returns nothing relevant, `rg` /
source read is allowed — then add the missing directory `AGENTS.md` row per the
WRITE discipline. kb does NOT replace grep; it goes first.

<!-- dox-check -->
## Pull request check for `AGENTS.md` rows

Which files need a row: files in a directory that has an `AGENTS.md`. Files in the repository root need none, and files
in an existing directory without an `AGENTS.md` need none until it gets one; never add them to this file. A new source
directory gets its own `AGENTS.md`. Without the `kb_*` tools, search with `rg` and read the files directly.

`.github/workflows/dox.yml` reports on a pull request: a changed file whose row was not updated, a deleted file that still
has a row, and in `src/` also a new file without a row, a new directory without an `AGENTS.md`, and a new row that
names a missing file. It does not ask for changes to `pom.xml` rows. With `--mode warn` in the workflow it only reports, with `--mode fail` it fails the pull request.
Run it before you push: `python3 .github/scripts/check-dox.py --base origin/develop` (`origin/master` in a repository
without `develop`).

Rows still right after the change? End a commit message with an empty line and then this line:
`Dox-Unchanged: <reason>`
It counts for every unchanged row of the pull request, so read them all first.
