# eef-widget Specification

## Purpose
The EEF widget subsystem provides the Eclipse EEF (Extended Editing Framework) integration that embeds a JQL Xtext editor as a custom widget in Sirius property views. This allows users to edit JQL expressions directly in the properties panel of Sirius diagrams.

## Architecture
- `JqlSiriusEefLifecycleManagerProvider` implements `IEEFLifecycleManagerProvider` and is registered via `plugin.xml` extension point `org.eclipse.eef.ide.ui.eefLifecycleManagerProvider`
- `JqlSiriusEefLifecycleManager` extends `AbstractEEFWidgetLifecycleManager` and manages the widget lifecycle (creation, refresh, disposal)
- `JqlSiriusController` extends `AbstractEEFCustomWidgetController` and handles model-to-widget data flow
- `JqlSiriusWidget` creates an embedded Xtext editor using `EmbeddedEditorFactory` with full JQL language support
- `JqlSiriusEditedResourceProvider` implements `IEditedResourceProvider` and supplies the synthetic XtextResource for the embedded editor
- `JqlSiriusResourceListener` implements `ResourceSetListener` and reacts to EMF resource changes to refresh the widget
- `CurrentPropertyCustomization` tracks the current EEF property context
- `ExpressionFieldType` enum defines expression purposes: GETTER, SETTER, FILTER, DEFAULT, RANGE, ISACTIVE

## Requirements

### Requirement: EEF lifecycle management
`JqlSiriusEefLifecycleManagerProvider` SHALL provide lifecycle managers for JQL editor widgets in Sirius property views.

#### Scenario: Widget creation
- **GIVEN** a Sirius diagram element is selected and the properties view shows an EEF form with a JQL expression field
- **WHEN** the EEF framework requests a lifecycle manager
- **THEN** `JqlSiriusEefLifecycleManagerProvider` provides a `JqlSiriusEefLifecycleManager` that creates and manages the embedded JQL editor

### Requirement: Embedded JQL editor
`JqlSiriusWidget` SHALL create a fully functional embedded Xtext editor for JQL expressions.

#### Scenario: Editor with content assist
- **GIVEN** the EEF widget is created for a JQL expression property
- **WHEN** the user interacts with the embedded editor
- **THEN** the editor provides syntax highlighting, content assist, and validation — all powered by the Guice-injected Xtext infrastructure

### Requirement: Expression field types
The widget SHALL support different expression field types that determine the editing context.

#### Scenario: Getter expression
- **WHEN** the `ExpressionFieldType` is `GETTER`
- **THEN** the editor context is configured for read expressions (e.g., derived attribute calculations)

#### Scenario: Filter expression
- **WHEN** the `ExpressionFieldType` is `FILTER`
- **THEN** the editor context is configured for boolean filter expressions

### Requirement: Resource synchronization
`JqlSiriusResourceListener` SHALL keep the embedded editor synchronized with EMF model changes.

#### Scenario: Model change propagation
- **GIVEN** the JQL editor widget is displaying an expression
- **WHEN** the underlying EMF resource is modified externally (e.g., by another editor)
- **THEN** `JqlSiriusResourceListener` detects the change and triggers a widget refresh

### Requirement: Synthetic resource management
`JqlSiriusEditedResourceProvider` SHALL provide a synthetic XtextResource for the embedded editor.

#### Scenario: Resource provision
- **GIVEN** the embedded editor needs a resource to parse JQL content
- **WHEN** the lifecycle manager initializes the widget
- **THEN** `JqlSiriusEditedResourceProvider` creates a synthetic `XtextResource` configured with the JQL language and linked to the current ESM model context
