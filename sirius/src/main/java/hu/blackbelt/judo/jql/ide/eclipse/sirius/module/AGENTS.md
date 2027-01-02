# AGENTS.md — `sirius/src/main/java/hu/blackbelt/judo/jql/ide/eclipse/sirius/module`

Guice modules that override the Xtext JQL language bindings for the Sirius plugin.

| File | Purpose |
| --- | --- |
| `SiriusJqlDslRuntimeModule.java` | Extends `JqlDslRuntimeModule`. `bindJqlDslValidator()` binds `SiriusJqlDslValidator` as an eager singleton (`@SingletonBinding(eager=true)`). |
| `SiriusJqlDslUiModule.java` | Extends `AbstractJqlDslUiModule`. Binds `SiriusJqlDslProposalProvider` and the nested `JudoContentAssistantFactory`. The factory sets an `HTMLTextPresenter` information control from the internal JFace package `org.eclipse.jface.internal.text.html`. |
