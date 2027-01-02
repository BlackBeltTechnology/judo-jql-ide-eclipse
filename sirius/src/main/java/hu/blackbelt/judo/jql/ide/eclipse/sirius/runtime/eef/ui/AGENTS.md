# AGENTS.md — `sirius/src/main/java/hu/blackbelt/judo/jql/ide/eclipse/sirius/runtime/eef/ui`

Runtime side of the embedded JQL editor inside EEF forms. Builds the editor's resource set from a copy of the ESM model and keeps it in sync with edits.

| File | Purpose |
| --- | --- |
| `CurrentPropertyCustomization.java` | Holds the `EObject` `currentProperty` and optional overrides `lower`, `upper` (Integer) and `type` (String) for validation and completion. Overrides default to null. Getters and setters only. |
| `JqlSiriusEditedResourceProvider.java` | `IEditedResourceProvider` for the embedded editor. `createResource()` adds `model_synthetic` (copy of the root `Model`), the `path` resource, `lower`/`upper`/`type` resources and `jql_synthetic.<ext>`. `refreshModel()` returns a RecordingCommand that rebuilds the copies. `resourceSet` is null until `createResource()` runs. |
| `JqlSiriusResourceListener.java` | `ResourceSetListener` that refreshes the validator and proposal provider and schedules validation. `getFilter` drops touch notifications and changes to expression attributes. `transactionAboutToCommit` calls `refreshModel()` on root transactions and unregisters when the current property is removed. |
| `JqlSiriusWidget.java` | Wraps the Xtext `EmbeddedEditor` for one JQL expression. `createEditor` registers the listener. `setValue(String)` updates the model and ignores null. `isNew()` stays true until `resetDirty()` runs. `dispose` disposes the text widget and removes the listener but not the editor. |
