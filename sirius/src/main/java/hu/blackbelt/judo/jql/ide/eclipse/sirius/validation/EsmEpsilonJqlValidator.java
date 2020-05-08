package hu.blackbelt.judo.jql.ide.eclipse.sirius.validation;

import hu.blackbelt.epsilon.runtime.execution.ExecutionContext;
import hu.blackbelt.epsilon.runtime.execution.api.Log;
import hu.blackbelt.epsilon.runtime.execution.contexts.EvlExecutionContext;
import hu.blackbelt.epsilon.runtime.execution.exceptions.EvlScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.exceptions.ScriptExecutionException;
import hu.blackbelt.epsilon.runtime.execution.model.emf.WrappedEmfModelContext;
import hu.blackbelt.judo.meta.esm.runtime.EsmModel;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import org.eclipse.epsilon.common.util.UriUtil;


import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static java.util.Collections.singletonMap;

public class EsmEpsilonJqlValidator {

    public static void validateEsmJql(Log log,
                                   EsmModel esmModel,
                                   URI scriptRoot) throws ScriptExecutionException, URISyntaxException, EsmModel.EsmValidationException {
        validateEsmJql(log, esmModel, scriptRoot, null, null);
    }

    public static void validateEsmJql(Log log,
                                   EsmModel esmModel,
                                   URI scriptRoot,
                                   Collection<String> expectedErrors,
                                   Collection<String> expectedWarnings) throws ScriptExecutionException, URISyntaxException, EsmModel.EsmValidationException {

    	Map<String, Object> injected = new HashMap();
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