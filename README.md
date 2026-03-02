# judo-jql-ide-eclipse

**Repository:** [BlackBeltTechnology/judo-jql-ide-eclipse](https://github.com/BlackBeltTechnology/judo-jql-ide-eclipse)
**License:** Eclipse Public License 2.0

This project provides Eclipse IDE integration for the JUDO Query Language (JQL). It delivers a Sirius-based visual editor with Xtext-powered text editing, content assist, and model validation — packaged as an Eclipse plugin installable via a P2 update site.

## Module Overview

The project is a multi-module Maven/Tycho build producing an Eclipse plugin, feature, and P2 update site.

```mermaid
graph TD
    sirius["sirius<br/><i>eclipse-plugin</i><br/>Main JQL editor plugin"]
    feature["feature<br/><i>eclipse-feature</i><br/>P2 installable feature"]
    site["site<br/><i>eclipse-repository</i><br/>P2 update site"]
    test["test<br/><i>jar</i><br/>JUnit 5 tests"]

    feature -->|includes| sirius
    site -->|packages| feature
    test -.->|tests| sirius
```

| Module | Packaging | Description |
|--------|-----------|-------------|
| `sirius` | eclipse-plugin | Main plugin: JQL text editor embedded in Sirius, content assist, validators, Guice DI modules, EEF property widgets |
| `feature` | eclipse-feature | Wraps the sirius plugin for Eclipse "Install New Software" |
| `site` | eclipse-repository | Produces the P2 update site (ZIP or URL) that users add to Eclipse |
| `test` | jar | JUnit 5 integration tests validating JQL expressions against the Northwind ESM model |

> **Note:** A `sirius-test` module exists in the POM but is currently commented out.

## Architecture

### Component Relationships

```mermaid
classDiagram
    class Activator {
        -Injector injector
        +getDefault() Activator
        +getInjector() Injector
        +start(BundleContext)
        +stop(BundleContext)
    }

    class SiriusJqlDslRuntimeModule {
        +bindJqlDslValidator() Class
    }

    class SiriusJqlDslUiModule {
        +bindIContentProposalProvider() Class
        +bindIContentAssistantFactory() Class
    }

    class SiriusJqlDslValidator {
        +checkExpression(Feature)
    }

    class SiriusJqlDslProposalProvider {
        +createProposals(ContentAssistContext)
    }

    Activator --> SiriusJqlDslRuntimeModule : creates injector
    Activator --> SiriusJqlDslUiModule : creates injector
    SiriusJqlDslRuntimeModule --> SiriusJqlDslValidator : binds
    SiriusJqlDslUiModule --> SiriusJqlDslProposalProvider : binds
    SiriusJqlDslValidator --|> JqlDslValidator
    SiriusJqlDslProposalProvider --|> AbstractJqlDslProposalProvider
```

### Content Assist Pipeline

```mermaid
sequenceDiagram
    participant User
    participant Widget as JqlSiriusWidget
    participant Provider as SiriusJqlDslProposalProvider
    participant Context as ExpressionProposalProviderContext
    participant Collector as ProposalCollector

    User->>Widget: type in JQL editor
    Widget->>Provider: createProposals(context)
    Provider->>Context: build context from model
    Provider->>Collector: collect proposals
    Note over Collector: FeatureProposalCollector<br/>FunctionProposalCollector<br/>NamespaceElementProposalCollector
    Collector-->>Provider: proposals
    Provider-->>Widget: completion list
    Widget-->>User: show proposals
```

### Validation Flow

```mermaid
sequenceDiagram
    participant Editor as JqlSiriusWidget
    participant Validator as SiriusJqlDslValidator
    participant ExprBuilder as JqlExpressionBuildingValidator
    participant Epsilon as EsmEpsilonJqlValidator
    participant ResourceHelper

    Editor->>Validator: validate JQL expression
    Validator->>ResourceHelper: resolve ESM model resources
    Validator->>ExprBuilder: build and validate expression tree
    ExprBuilder->>ExprBuilder: PrimitiveTypeValidator / ReferenceTypeValidator
    Validator->>Epsilon: run EVL constraints
    Epsilon-->>Validator: validation results
    Validator-->>Editor: markers / diagnostics
```

### External Dependencies

```mermaid
graph LR
    subgraph "Eclipse Platform"
        EEF[Eclipse EEF<br/>Properties Widgets]
        Sirius[Sirius<br/>Visual Modeling]
        Xtext[Xtext 2.39<br/>DSL Framework]
        EMF[Eclipse EMF<br/>Model Framework]
    end

    subgraph "JUDO Ecosystem"
        JQL[judo-meta-jql<br/>JQL Grammar]
        ESM[judo-meta-esm<br/>Entity Model]
        Expr[judo-meta-expression<br/>Expression Model]
        Measure[judo-meta-measure<br/>Measure Model]
    end

    subgraph "Runtime"
        Epsilon[Epsilon Runtime<br/>EVL Validation]
        Guice[Google Guice 5.1<br/>Dependency Injection]
    end

    subgraph "This Plugin"
        Plugin[jql-ide-eclipse<br/>sirius module]
    end

    Plugin --> EEF
    Plugin --> Sirius
    Plugin --> Xtext
    Plugin --> EMF
    Plugin --> JQL
    Plugin --> ESM
    Plugin --> Expr
    Plugin --> Measure
    Plugin --> Epsilon
    Plugin --> Guice
```

## Build & Compilation

### Prerequisites

- **Java:** JDK 21 (Zulu recommended)
- **Maven:** 3.5.4+ (or use the included Maven wrapper `./mvnw`)
- **Repository access:** BlackBelt Nexus credentials are required (see [Maven Settings](#maven-settings) below)

### Commands

```bash
# Full build (compile, test, package update site)
./mvnw clean install

# Run tests only
./mvnw clean test

# Run a single test class
./mvnw test -pl test -Dtest=NorthwindEsmModelTest
```

### Build Lifecycle

```mermaid
flowchart LR
    validate --> compile
    compile --> test
    test --> package
    package --> verify
    verify --> install

    compile -->|Tycho| osgi["OSGi Bundle"]
    compile -->|Xtend| xtend["Xtend Code Gen"]
    package -->|Tycho| p2["P2 Site"]
    verify -->|JaCoCo| coverage["Coverage Report"]
    install -->|sign-artifacts| sign["GPG Sign"]
```

The build uses **Tycho 4.0.13** to produce Eclipse plugin artifacts. P2 repositories for JUDO dependencies are resolved from Maven coordinates (`mvn:` scheme). The **flatten-maven-plugin** handles CI-friendly `${revision}` version substitution.

### Maven Settings

The project references non-public artifacts from the BlackBelt Nexus repository. Add this to your `~/.m2/settings.xml`:

```xml
<servers>
    <server>
        <id>blackbelt-nexus-mirror</id>
        <username>${env.BLACKBELT_NEXUS_USERNAME}</username>
        <password>${env.BLACKBELT_NEXUS_PASSWORD}</password>
    </server>
</servers>

<mirrors>
    <mirror>
        <id>blackbelt-nexus-mirror</id>
        <name>blackbelt-nexus-mirror</name>
        <url>https://nexus.blackbelt.cloud/repository/maven</url>
        <mirrorOf>central</mirrorOf>
    </mirror>
</mirrors>
```

### Maven Profiles

| Profile | Purpose |
|---------|---------|
| `modules` | Active by default. Includes all submodules (sirius, feature, site, test) |
| `sign-artifacts` | GPG-signs all artifacts for release |
| `release-dummy` | Deploys to `/tmp` for local testing |
| `release-judong` | Deploys to JudoNG Nexus repository |
| `release-central` | Deploys to Maven Central via Sonatype OSSRH |
| `generate-github-asciidoc-diagrams` | Generates diagram images from AsciiDoc sources |
| `update-source-code-license` | Updates EPL v2 license headers in source files |

## Version Policy

Maven and Eclipse have different versioning conventions:

| Convention | Snapshot | Release |
|-----------|----------|---------|
| Maven | `1.1.0-SNAPSHOT` | `1.1.0` |
| Eclipse/OSGi | `1.1.0.qualifier` | `1.1.0.v20260225` |

Tycho automatically maps between these during the build. In CI, branch name and commit number are encoded into the qualifier (e.g., `1.0.1.develop_40`) to identify the source of every build.

## Installation

1. Build the project to produce the P2 update site in `site/target/repository/`
2. In Eclipse: **Help > Install New Software > Add...**
3. Point to the local `site/target/repository/` folder or a published update site URL

Alternatively, download a ZIP release from [GitHub Releases](https://github.com/BlackBeltTechnology/judo-jql-ide-eclipse/releases).

## Eclipse Development Setup

To import and work on this project in Eclipse, install these plugins first:

- **m2e** (Maven integration)
- **Epsilon** (model management)
- **Eclipse Modeling Tools** (EMF, Sirius)
- **Xtext/Xtend** (for code generation: run `src/workflow/generateModel.mwe2` as MWE2 Workflow)

Or use the pre-built **JUDO Eclipse** distribution.

## Troubleshooting

### JUnit in Eclipse

Tycho does not automatically add JUnit to the classpath. The workaround is a `JUNIT_CONTAINER` classpath entry and JUnit added to `Require-Bundle` in MANIFEST.MF. See [Eclipse Bug 534587](https://bugs.eclipse.org/bugs/show_bug.cgi?id=534587).

### Lombok

Tycho does not support Lombok annotation processing directly. Lombok is not used in the Eclipse plugin modules — all generated code is pre-generated. See [Lombok Issue 285](https://github.com/rzwitserloot/lombok/issues/285).
