# AGENTS.md — `sirius/src/main/java/hu/blackbelt/judo/jql/ide/eclipse/sirius/internal`

Internal EEF glue: maps Sirius custom-widget identifiers to JQL expression fields and wires the JQL editor widget into the EEF lifecycle.

| File | Purpose |
| --- | --- |
| `ExpressionFieldType.java` | Enum `ExpressionFieldType` with `GETTER`, `SETTER`, `FILTER`, `DEFAULT`, `RANGE`, `ISACTIVE`. `getById(String)` matches by suffix (`endsWith`) and returns null when no id matches. Only `ISACTIVE` sets a type (`Boolean`). |
| `JqlSiriusController.java` | EEF `AbstractEEFCustomWidgetController`. `refresh()` evaluates the `value` custom expression into the consumer set by `onNewValue`. It passes the consumer unchecked, so it is null after `removeValueConsumer`. `onValidation` only calls super. |
| `JqlSiriusEefLifecycleManager.java` | EEF lifecycle manager. Creates `JqlSiriusWidget` with the injector from `JqlSiriusLanguageInjector`. Commits text through the `setValue` expression 500 ms after the last edit (`COMMIT_DELAY`) and on hide when dirty. `modelListener` is added on each `aboutToBeShown` and never removed. `executorService` is not shut down in `dispose`. |
| `JqlSiriusEefLifecycleManagerProvider.java` | `IEEFLifecycleManagerProvider`. `canHandle` and static `isExpressionIdentifier` accept a custom widget whose identifier ends with an `ExpressionFieldType` id. `getLifecycleManager` returns a `JqlSiriusEefLifecycleManager`. |
