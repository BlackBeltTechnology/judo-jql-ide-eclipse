package hu.blackbelt.judo.jql.ide.eclipse.sirius.model;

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

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.UUID;
import java.util.function.Function;

import hu.blackbelt.judo.meta.expression.builder.jql.*;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;

import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.expression.TypeName;
import hu.blackbelt.judo.meta.expression.adapters.esm.EsmModelAdapter;
import hu.blackbelt.judo.meta.expression.support.ExpressionModelResourceSupport;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlExpression;

public class ExpressionBuilderProvider {

    protected JqlExpressionBuilder expressionBuilder;

    protected EsmModelAdapter modelAdapter;

    public ExpressionBuilderProvider(EObject currentModelElement, boolean resolveDerived) {
        this(currentModelElement, e -> new EsmModelAdapter(e, e), resolveDerived);
    }

    public ExpressionBuilderProvider(EObject currentModelElement, Function<ResourceSet, EsmModelAdapter> esmModelProviderForResource, boolean resolveDerived) {
        if (modelAdapter == null) {
            ResourceSet esmResourceSet = currentModelElement.eResource().getResourceSet();
            ExpressionModelResourceSupport expressionModelResourceSupport = ExpressionModelResourceSupport
                    .expressionModelResourceSupportBuilder().uri(URI.createURI("urn:sirius.judo-meta-expression"))
                    .build();

            synchronized (esmResourceSet) {
                modelAdapter = esmModelProviderForResource.apply(esmResourceSet);
            }
            expressionBuilder = new JqlExpressionBuilder(modelAdapter, expressionModelResourceSupport.getResource());
            expressionBuilder.setResolveDerived(resolveDerived);
        }
    }

    public JqlExpressionBuilder getExpressionBuilder() {
        return expressionBuilder;
    }

    public Expression createExpression(EntityType currentEntity, JqlExpression jqlExpression) {
        return expressionBuilder.createExpression(CreateExpressionArguments.builder()
                                                                           .withClazz(currentEntity)
                                                                           .withJqlExpression(jqlExpression)
                                                                           .build()
        );
    }

    public Expression createExpression(EntityType currentEntity, JqlExpression jqlExpression, ExpressionBuildingVariableResolver context) {
        return expressionBuilder.createExpression(CreateExpressionArguments.builder()
                                                                           .withClazz(currentEntity)
                                                                           .withJqlExpression(jqlExpression)
                                                                           .withContext(context)
                                                                           .build()
        );
    }


    public EsmModelAdapter getModelAdapter() {
        return modelAdapter;
    }

    public TypeName getTypeName(NamespaceElement namespaceElement) {
        return modelAdapter.buildTypeName(namespaceElement).get();
    }

}
