# AGENTS.md — `sirius/src/main/java/hu/blackbelt/judo/jql/ide/eclipse/sirius`

Plugin root of the JQL Sirius integration. Starts the Guice injector and exposes it to the rest of the plugin.

| File | Purpose |
| --- | --- |
| `Activator.java` | `AbstractUIPlugin` with `PLUGIN_ID`. `start` builds the injector in `createInjector()` from the runtime module, `SharedStateModule` and the UI module, merged with `Modules2.mixin`. `getInjector()` returns null before `start` and after `stop`. |
| `JqlSiriusLanguageInjector.java` | Accessor `getInjector()` that returns `Activator.getDefault().getInjector()`. Fails with a NullPointerException when the plugin is not started, because `getDefault()` is then null. |
