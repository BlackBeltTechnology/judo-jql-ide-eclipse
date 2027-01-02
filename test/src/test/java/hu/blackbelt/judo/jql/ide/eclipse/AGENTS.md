# AGENTS.md — `test/src/test/java/hu/blackbelt/judo/jql/ide/eclipse`

Package root of the JQL IDE test module. Holds a single end-to-end model check.

| File | Purpose |
| --- | --- |
| `NorthwindEsmModelTest.java` | JUnit test `testModelIsValid`. Loads `NorthwindEsmModel.fullDemo()`, runs `EsmEpsilonValidator.validateEsm` and then `EsmEpsilonJqlValidator.validateEsmJql`, each with a `BufferedSlf4jLogger`. Fails when either validator throws. |
