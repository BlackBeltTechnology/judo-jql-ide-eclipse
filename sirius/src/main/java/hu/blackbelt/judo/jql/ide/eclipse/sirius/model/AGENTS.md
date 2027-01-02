# AGENTS.md — `sirius/src/main/java/hu/blackbelt/judo/jql/ide/eclipse/sirius/model`

Bridge between the Sirius ESM model resources and the JQL expression builder. Resolves the current element and builds expressions against it.

| File | Purpose |
| --- | --- |
| `ExpressionBuilderProvider.java` | Wraps `JqlExpressionBuilder` for one ESM model. `createExpression(EntityType, JqlExpression[, ExpressionBuildingVariableResolver])` and `getTypeName(NamespaceElement)`. The adapter is set up under `synchronized` on the ResourceSet. `getTypeName` throws NoSuchElementException when the name does not resolve. |
| `ResourceHelper.java` | Helpers. Resource-based (`<key>_synthetic`): `getCurrentProperty`, `getModel`, `getSyntheticCurrentTransferObject`, `createCurrentElementPathResource`, `createCustomResource`, `getCustomResourceValue`. EObject: `getCurrentTransferObject`, `getMappedEntityType`. `getModel` throws NPE if `model_synthetic` is absent. `createCustomResource` sets instance type only for String and Integer. |
