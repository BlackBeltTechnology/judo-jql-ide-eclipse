# AGENTS.md — `sirius/src/main/java/hu/blackbelt/judo/jql/ide/eclipse/sirius/testsupport`

Main-source test helpers for content-assist tests. Used by the UI test module; not part of the runtime plugin logic.

| File | Purpose |
| --- | --- |
| `SiriusContentAssistTestSupport.java` | Holds the `Model` and `currentElement` (`getModel`, `getCurrentElement`, `setCurrentElement`). Nested `InteractiveDialog` is an SWT dialog that lists completions. Its key check `(e.stateMask \| SWT.CONTROL) != 0` is always true, so a plain space key also triggers completion. |
