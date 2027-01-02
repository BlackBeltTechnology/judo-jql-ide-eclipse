# AGENTS.md — `sirius/src/main/epsilon/validations`

Epsilon EVL validation rules for JQL expressions in ESM models. The entry file imports the rule file.

| File | Purpose |
| --- | --- |
| `esm-jql-evl-validator.evl` | EVL entry file. Imports `esmjql.evl`. In `pre` declares `jqlValidator` (Native `hu.blackbelt.judo.jql.ide.eclipse.sirius.validation.JqlEvlValidator`) and `esmUtils` (Native `hu.blackbelt.judo.meta.esm.runtime.EsmUtils`). |
| `esmjql.evl` | EVL constraints for `DataMember`, `OneWayRelationMember`, `TwoWayRelationMember`, `Access` and `ActorType`. Each `check` calls `jqlValidator` and passes when the error result is null. Uses `esmUtils` without declaring it. Two-way relations have no getter constraint. |
