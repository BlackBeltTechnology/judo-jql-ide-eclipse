# sirius-plugin Specification

## Purpose
The sirius plugin module is the main Eclipse plugin (OSGi bundle) that provides JQL editor integration within Eclipse Sirius visual modeling environments. It manages the plugin lifecycle, Guice dependency injection, and Xtext language configuration.

## Architecture
- `Activator` extends `AbstractUIPlugin` and creates a Guice injector by mixing `SiriusJqlDslRuntimeModule`, `SharedStateModule`, and `SiriusJqlDslUiModule`
- `JqlSiriusLanguageInjector` configures the Xtext language infrastructure for JQL within the Sirius context
- `SiriusJqlDslRuntimeModule` extends `JqlDslRuntimeModule` and binds the custom `SiriusJqlDslValidator`
- `SiriusJqlDslUiModule` extends `AbstractJqlDslUiModule` and binds `SiriusJqlDslProposalProvider` and `JudoContentAssistantFactory`
- `ResourceHelper` provides static utility methods for resolving EMF resources from Sirius sessions
- `ExpressionBuilderProvider` supplies JQL expression builder instances configured for the current ESM model context

## Requirements

### Requirement: Plugin lifecycle management
The Activator SHALL manage the OSGi bundle lifecycle and create a shared Guice injector on plugin start.

#### Scenario: Plugin activation
- **GIVEN** the Eclipse workbench is running and the sirius bundle is installed
- **WHEN** the bundle is activated (lazy activation policy)
- **THEN** `Activator.start()` creates a Guice injector mixing all three modules and stores it as a singleton

#### Scenario: Injector access
- **GIVEN** the plugin has been activated
- **WHEN** any component calls `Activator.getDefault().getInjector()`
- **THEN** the shared Guice injector is returned with all bindings for validators, proposal providers, and UI components

### Requirement: Guice module composition
The runtime and UI modules SHALL correctly bind Sirius-specific implementations to the Xtext extension points.

#### Scenario: Runtime module binds validator
- **GIVEN** the `SiriusJqlDslRuntimeModule` is loaded
- **WHEN** the injector resolves `JqlDslValidator`
- **THEN** `SiriusJqlDslValidator` is provided as a singleton (eager binding)

#### Scenario: UI module binds content assist
- **GIVEN** the `SiriusJqlDslUiModule` is loaded
- **WHEN** the injector resolves `IContentProposalProvider`
- **THEN** `SiriusJqlDslProposalProvider` is provided

### Requirement: Resource resolution from Sirius sessions
`ResourceHelper` SHALL resolve EMF model resources (ESM, Expression, Measure) from a Sirius editing session.

#### Scenario: Resolve ESM resource
- **GIVEN** a Sirius session is open with an ESM model loaded
- **WHEN** `ResourceHelper` is asked to resolve the ESM resource
- **THEN** the correct `Resource` from the session's `ResourceSet` is returned
