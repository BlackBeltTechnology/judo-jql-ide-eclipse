# AGENTS.md — `sirius/src/main/java/hu/blackbelt/judo/jql/ide/eclipse/sirius/validation`

JQL validation for the Sirius editor: Xtext check, Epsilon EVL bridge, expression type checks, and the ModelTree editor.

| File | Purpose |
| --- | --- |
| `EsmEpsilonJqlValidator.java` | Runs `esmjql.evl` through the Epsilon EVL runtime. `validateEsmJql` injects `esmUtils` and `jqlValidator`, logs EVL errors and throws `EsmModel.EsmValidationException`. `calculateEsmJqlValidationScriptURI` maps jar, bundle and directory code sources to `validations/`. |
| `JqlEvlValidator.java` | EVL-facing checks `getterIsValid`, `defaultIsValid`, `rangeIsValid` and `isActiveIsValid`. Each returns an error string or null. `getterIsValid` returns null for query DataMembers and relations, not `Access` (TODO JNG-2688). Unexpected exceptions are printed to System.out and their message is returned. |
| `JqlExpressionBuildingValidator.java` | `collectExpressionBuildingErrors` builds the expression, collects build errors and type-checks it against its property. It caches an `ExpressionBuilderProvider` on the first call and reuses it for later properties. `ReferenceTypeValidator` throws NullPointerException when a `TransferObjectType` target has no mapped entity. |
| `ModelTreeEditor.java` | Sirius `DTreeEditor` for the `ModelTree` view in `representations.aird`. `findRepresentationDescriptor` throws NoSuchElementException when the first view has no `ModelTree` descriptor, and returns null when there is no view. `setFocusOnEditor` fails on an empty tree. Its javadoc names a `fragmentPath` parameter that does not exist. |
| `ModelTreeEditorActionBarContributor.java` | Sirius `DTreeActionBarContributor` subclass. `addCreateTreeItemMenu` is empty, so no create-tree-item menu is added. `contributeToToolBar` only calls super. |
| `SiriusJqlDslValidator.java` | Xtext `JqlDslValidator` subclass. `@Check collectExpressionBuildingErrors` validates root JQL expressions only (no container), with one `JqlExpressionBuildingValidator` per `Resource`. Exceptions are reported as errors. `refreshModel` clears the cache. |
