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

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.xtext.validation.Check;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ResourceHelper;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuildingError;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlExpression;
import hu.blackbelt.judo.meta.jql.validation.JqlDslValidator;

public class SiriusJqlDslValidator extends JqlDslValidator {

    private Map<Resource, JqlExpressionBuildingValidator> validators = new ConcurrentHashMap<>();

    public SiriusJqlDslValidator() {
    }

    @Check
    public void collectExpressionBuildingErrors(JqlExpression jqlExpression) {
        if (jqlExpression.eContainer() == null) {
            try {
                TransferObjectType currentTransferObject = ResourceHelper.getSyntheticCurrentTransferObject(jqlExpression.eResource().getResourceSet());
                EntityType currentEntity = ResourceHelper.getMappedEntityType(currentTransferObject);
                EObject currentProperty = ResourceHelper.getCurrentProperty(jqlExpression.eResource().getResourceSet());
                if (!validators.containsKey(jqlExpression.eResource())) {
                    validators.put(jqlExpression.eResource(), new JqlExpressionBuildingValidator());
                }
                JqlExpressionBuildingValidator jqlExpressionBuildingValidator = validators.get(jqlExpression.eResource());
                List<JqlExpressionBuildingError> errors = jqlExpressionBuildingValidator
                        .collectExpressionBuildingErrors(jqlExpression, currentEntity, currentProperty, false);
                for (JqlExpressionBuildingError error : errors) {
                    error(error.getDescription(), error.getJclObject(), null);
                }
            } catch (Exception e) {
                error(e.getMessage(), jqlExpression, null);
            }
        }
    }

    public void refreshModel() {
        validators.clear();
    }

}
