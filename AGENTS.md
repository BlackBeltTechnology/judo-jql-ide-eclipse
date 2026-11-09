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
- **JaCoCo 0.8.12** — code coverage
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
