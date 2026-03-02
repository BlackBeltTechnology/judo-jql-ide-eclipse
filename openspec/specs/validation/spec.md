# validation Specification

## Purpose
The validation subsystem validates JQL expressions in the Sirius editor context. It extends the base JQL validator with ESM-aware expression building validation and Epsilon EVL constraint checking.

## Architecture
- `SiriusJqlDslValidator` extends `JqlDslValidator` with Sirius-specific validation logic for JQL expressions
- `JqlExpressionBuildingValidator` validates expression trees by attempting to build them using the expression builder; contains inner classes `PrimitiveTypeValidator` and `ReferenceTypeValidator` for type-specific validation
- `EsmEpsilonJqlValidator` uses Epsilon runtime to execute EVL validation scripts against ESM models with JQL expressions
- `JqlEvlValidator` is registered as an Epsilon tool via `plugin.xml` extension point `org.eclipse.epsilon.common.dt.tool`
- `ModelTreeEditor` extends Sirius `DTreeEditor` for `.model` file visualization with `ModelTreeEditorActionBarContributor`
- EVL script `validations/esm-jql-evl-validator.evl` is bound to multiple ESM namespace URIs

## Requirements

### Requirement: JQL expression syntax validation
`SiriusJqlDslValidator` SHALL validate JQL expression syntax within the Sirius editing context.

#### Scenario: Valid JQL expression
- **GIVEN** a JQL expression is entered in a Sirius EEF property widget
- **WHEN** the validator runs
- **THEN** no error markers are produced if the expression is syntactically correct

#### Scenario: Invalid JQL expression
- **GIVEN** a JQL expression with syntax errors is entered
- **WHEN** the validator runs
- **THEN** appropriate error markers with position information are produced

### Requirement: Expression building validation
`JqlExpressionBuildingValidator` SHALL validate that JQL expressions can be successfully built into the expression metamodel AST.

#### Scenario: Primitive type expression validation
- **GIVEN** a JQL expression targeting a primitive type attribute (e.g., `self.name`)
- **WHEN** `PrimitiveTypeValidator` validates the expression
- **THEN** the expression is built using `ExpressionBuilderProvider` and type compatibility is verified

#### Scenario: Reference type expression validation
- **GIVEN** a JQL expression targeting a reference/relation (e.g., `self.orders`)
- **WHEN** `ReferenceTypeValidator` validates the expression
- **THEN** the expression is built and the reference target type is verified against the ESM model

### Requirement: Epsilon EVL constraint validation
`EsmEpsilonJqlValidator` SHALL execute Epsilon EVL scripts to validate JQL expressions against ESM model constraints.

#### Scenario: Run EVL validation
- **GIVEN** an ESM model with JQL expressions is loaded in a Sirius session
- **WHEN** EVL validation is triggered (via `esm-jql-evl-validator.evl`)
- **THEN** the validator runs all EVL constraints against the model and reports violations as Eclipse markers

#### Scenario: EVL namespace binding
- **GIVEN** the `plugin.xml` registers EVL constraints for ESM namespace URIs (namespace, type, structure, script, expression, accesspoint, gui, authentication, authorization, measure, operation)
- **WHEN** a model element with a matching namespace URI is validated
- **THEN** the EVL constraints from `esm-jql-evl-validator.evl` are applied

### Requirement: Model Tree editor
`ModelTreeEditor` SHALL provide a custom Eclipse editor for visualizing `.model` files as trees.

#### Scenario: Open model file
- **GIVEN** a `.model` file exists in the workspace
- **WHEN** the user opens it with the "Model Tree" editor
- **THEN** `ModelTreeEditor` renders the model as a Sirius tree view with `ModelTreeEditorActionBarContributor` providing toolbar actions
