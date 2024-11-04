package hu.blackbelt.judo.jql.ide.eclipse.sirius.validation;

/*-
 * #%L
 * Judo :: Jql :: Model :: JQL IDE Sirius Integration
 * %%
 * Copyright (C) 2018 - 2023 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import org.eclipse.epsilon.common.util.UriUtil;

import hu.blackbelt.epsilon.runtime.execution.ExecutionContext;
import org.slf4j.Logger;
import hu.blackbelt.epsilon.runtime.execution.contexts.EvlExecutionContext;
import hu.blackbelt.epsilon.runtime.execution.exceptions.EvlScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.exceptions.ScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;

public class EsmEpsilonJqlValidator {

    public static void validateEsmJql(Logger log,
                                   EsmModel esmModel,
                                   URI scriptRoot) throws ScriptExecutionException, URISyntaxException, EsmModel.EsmValidationException {
        validateEsmJql(log, esmModel, scriptRoot, null, null);
    }

    public static void validateEsmJql(Logger log,
                                   EsmModel esmModel,
                                   URI scriptRoot,
                                   Collection<String> expectedErrors,
                                   Collection<String> expectedWarnings) throws ScriptExecutionException, URISyntaxException, EsmModel.EsmValidationException {

        Map<String, Object> injected = new HashMap<>();
        injected.put("esmUtils", new EsmUtils());
        injected.put("jqlValidator", new JqlEvlValidator());

        ExecutionContext executionContext = ExecutionContext.executionContextBuilder()
                .log(log)
                .resourceSet(esmModel.getResourceSet())
                .metaModels(emptyList())
                .modelContexts(asList(
                        WrappedEmfModelContext.wrappedEmfModelContextBuilder()
                                .log(log)
                                .name("ESMJQL")
                                .resource(esmModel.getResource())
                                .validateModel(false)
                                .build()))
                .injectContexts(injected)
                .build();

        try {
            // run the model / metadata loading
            executionContext.load();

            // Transformation script
            executionContext.executeProgram(
                    EvlExecutionContext.evlExecutionContextBuilder()
                            .source(UriUtil.resolve("esmjql.evl", scriptRoot))
                            .expectedErrors(expectedErrors)
                            // TODO: https://github.com/eclipse/epsilon/issues/133
                            .parallel(false)
                            .expectedWarnings(expectedWarnings)
                            .build());
        } catch (EvlScriptExecutionException ex) {
            log.error("EVL validation failed: " + ex.getMessage() +
                    "\n  - unexpected errors: " + ex.getUnexpectedErrors() +
                    "\n  - unexpected warnings: " + ex.getUnexpectedWarnings() +
                    "\n  - missing errors: " + ex.getErrorsNotFound() +
                    "\n  - missing warnings: " + ex.getWarningsNotFound());
            throw new EsmModel.EsmValidationException(esmModel);
        } finally {
            executionContext.commit();
            try {
                executionContext.close();
            } catch (Exception e) {
                log.error("Unable to close EVL execution context", e);
            }
        }

    }

    public static URI calculateEsmJqlValidationScriptURI() throws URISyntaxException {
        URI esmRoot = EsmEpsilonJqlValidator.class.getProtectionDomain().getCodeSource().getLocation().toURI();
        if (esmRoot.toString().endsWith(".jar")) {
            esmRoot = new URI("jar:" + esmRoot.toString() + "!/validations/");
        } else if (esmRoot.toString().startsWith("jar:bundle:")) {
            // bundle://37.0:0/validations/
            // jar:bundle://37.0:0/!/validations/esm.evl
            esmRoot = new URI(esmRoot.toString().substring(4, esmRoot.toString().indexOf("!")) + "validations/");
        } else {
            esmRoot = new URI(esmRoot.toString() + "/validations/");
        }
        return esmRoot;

    }
}
