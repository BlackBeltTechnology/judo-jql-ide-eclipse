# AGENTS.md — `sirius-test/src/test/java/hu/blackbelt/judo/jql/ide/eclipse/sirius/ui/test`

UI content-assist tests for the Sirius JQL editor. Tests run on the Xtext injector of the Sirius plugin.

| File | Purpose |
| --- | --- |
| `JqlContentAssistTest.java` | JUnit 5 subclass of `AbstractContentAssistTest`. `testModel()` builds the demo ESM model; `namespace` and `attribute` assert proposals. `interactive` runs only with system property `interactive=true`. `createModel()` rebuilds the model before each test. |
| `JqlSiriusUiInjectorProvider.java` | Xtext `IInjectorProvider` for the UI tests. `getInjector()` returns `Activator.getDefault().getInjector()`, so tests use the Sirius plugin's module overrides. No null check on the activator. |
