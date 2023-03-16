package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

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

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ExpressionBuilderProvider;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.expression.CollectionExpression;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.expression.TypeName;
import hu.blackbelt.judo.meta.expression.adapters.esm.EsmModelAdapter;
import hu.blackbelt.judo.meta.expression.builder.jql.ExpressionBuildingVariableResolver;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuildException;
import hu.blackbelt.judo.meta.expression.constant.Instance;
import hu.blackbelt.judo.meta.expression.constant.util.builder.InstanceBuilder;
import hu.blackbelt.judo.meta.expression.variable.Variable;
import hu.blackbelt.judo.meta.jql.jqldsl.FunctionCall;
import hu.blackbelt.judo.meta.jql.jqldsl.FunctionedExpression;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlExpression;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlFunction;

public class ExpressionProposalProviderContext extends AbstractProposalProviderContext {

    protected ExpressionBuilderProvider expressionBuilderProvider;

    private Deque<List<Variable>> addedVariableListQueue = new ArrayDeque<>();

    public ExpressionProposalProviderContext(ContentAssistContext contentAssistContext) {
        this(contentAssistContext, ExpressionBuilderProvider.class);
    }

    public ExpressionProposalProviderContext(ContentAssistContext contentAssistContext,
            Class<? extends ExpressionBuilderProvider> expressionBuilderProviderClass) {
        super(contentAssistContext);
        try {
            expressionBuilderProvider = expressionBuilderProviderClass.getConstructor(EObject.class, Boolean.TYPE)
                    .newInstance(getEsmModel(), false);
        } catch (InstantiationException | IllegalAccessException | IllegalArgumentException | InvocationTargetException
                | NoSuchMethodException | SecurityException e) {
            throw new RuntimeException(e);
        }
    }

    protected Expression createExpression(JqlExpression jqlExpression) {
        try {
            return expressionBuilderProvider.createExpression(getCurrentSelf(), jqlExpression);
        } catch (JqlExpressionBuildException e) {
            return e.getPartialExpression();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public Expression createExpression(JqlExpression jqlExpression, ExpressionBuildingVariableResolver variableResolver) {
        return expressionBuilderProvider.createExpression(getCurrentSelf(), jqlExpression, variableResolver);
    }

    public void addLambdaVariablesToScope(EObject leaf, ExpressionBuildingVariableResolver variableResolver) {
        EObject elem = leaf;
        Deque<JqlFunction> functions = new ArrayDeque<>();
        List<Variable> addedVariables = new ArrayList<>();
        while (elem != null && elem.eContainer() != null) {
            if (elem.eContainer() instanceof JqlFunction) {
                JqlFunction function = (JqlFunction) elem.eContainer();
                if (function.getLambdaArgument() != null) {
                    functions.push(function);
                }
            }
            elem = elem.eContainer();
        }
        for (JqlFunction function : functions) {
            String variableName = function.getLambdaArgument();
            if (!variableResolver.resolveVariable(variableName).isPresent()) {
                FunctionCall functionCall = (FunctionCall) function.eContainer();
                FunctionedExpression copy = AbstractProposalProviderContext.deleteFromParentCopy(FunctionedExpression.class, functionCall);
                // operandExpression must be a CollectionExpression
                CollectionExpression operandExpression = (CollectionExpression) createExpression(copy, variableResolver);
                Object objectType = operandExpression.getObjectType(getExpressionModelAdapter());
                TypeName typeName = getExpressionModelAdapter().buildTypeName((NamespaceElement) objectType).get();
                Instance instance = InstanceBuilder.create().withElementName(typeName).withName(variableName).build();
                variableResolver.pushVariable(instance);
                addedVariables.add(instance);
            }
        }
        addedVariableListQueue.push(addedVariables);
    }

    public List<Variable> popLambdaVariablesFromScope(ExpressionBuildingVariableResolver variableResolver) {
        List<Variable> poppedList;
        if (!addedVariableListQueue.isEmpty()) {
            poppedList = addedVariableListQueue.pop();
            for (Variable variable : poppedList) {
                variableResolver.removeVariable(variable);
            }
        } else {
            poppedList = Collections.emptyList();
        }
        return poppedList;
    }

    @Override
    public EsmModelAdapter getExpressionModelAdapter() {
        return expressionBuilderProvider.getModelAdapter();
    }

}
