# content-assist Specification

## Purpose
The content assist subsystem provides JQL code completion proposals within Sirius-embedded Xtext editors. It collects proposals for features (attributes/references), functions, enum values, qualified names, and lambda arguments from the ESM metamodel context.

## Architecture
- `SiriusJqlDslProposalProvider` extends `AbstractJqlDslProposalProvider` and implements `SiriusJqlDslCompletionProposalFactory`; it serves as the main entry point for content assist
- `AbstractProposalProvider<T>` is a generic base class with an inner `Proposal`/`Proposal.Builder` for structured proposal construction
- `ExpressionProposalProviderContext` extends `AbstractProposalProviderContext` and provides ESM model context (current type, expression position, available features)
- Concrete providers: `FeatureNameProposalProvider`, `FunctionNameProposalProvider`, `EnumValueProposalProvider`, `QualifiedNameElementProposalProvider`, `FunctionParameterExpressionProposalProvider`, `FunctionLambdaArgumentProposalProvider`
- `ProposalCollector<T extends EObject>` interface with implementations: `FeatureProposalCollector`, `FunctionProposalCollector`, `NamespaceElementProposalCollector`
- `FunctionProposal` and `ExpressionFunctionProposals` (extends `AbstractFunctionProposals`) provide function signature display

## Requirements

### Requirement: Feature name completion
The content assist SHALL propose attribute and reference names from the current ESM entity type context.

#### Scenario: Propose attributes of an entity
- **GIVEN** the cursor is in a JQL expression after a navigation dot (e.g., `customer.`)
- **WHEN** content assist is triggered
- **THEN** `FeatureNameProposalProvider` uses `FeatureProposalCollector` to collect all attributes and references of the resolved entity type and presents them as proposals

### Requirement: Function name completion
The content assist SHALL propose available JQL functions matching the current expression context.

#### Scenario: Propose functions for a type
- **GIVEN** the cursor is after a `!` operator or in a function call position
- **WHEN** content assist is triggered
- **THEN** `FunctionNameProposalProvider` uses `FunctionProposalCollector` to collect applicable functions and presents them with signature information via `FunctionProposal`

### Requirement: Enum value completion
The content assist SHALL propose enum literal values when the expression context expects an enumeration type.

#### Scenario: Propose enum literals
- **GIVEN** the expression context expects a value of an enumeration type
- **WHEN** content assist is triggered
- **THEN** `EnumValueProposalProvider` proposes the available literals of the expected enum type

### Requirement: Qualified name completion
The content assist SHALL propose qualified name elements for navigating the ESM namespace.

#### Scenario: Propose namespace elements
- **GIVEN** the cursor is in a qualified name position (e.g., package navigation)
- **WHEN** content assist is triggered
- **THEN** `QualifiedNameElementProposalProvider` uses `NamespaceElementProposalCollector` to collect matching namespace elements

### Requirement: Lambda argument completion
The content assist SHALL propose lambda argument names in function lambda expressions.

#### Scenario: Propose lambda parameters
- **GIVEN** the cursor is inside a lambda body of a collection function (e.g., `items!filter(i | i.`)
- **WHEN** content assist is triggered
- **THEN** `FunctionLambdaArgumentProposalProvider` proposes the lambda parameter and its navigable features
