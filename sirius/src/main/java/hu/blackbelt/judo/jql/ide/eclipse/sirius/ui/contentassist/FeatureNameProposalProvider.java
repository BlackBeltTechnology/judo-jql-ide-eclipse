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

import java.util.ArrayList;
import java.util.List;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.EcoreUtil;

import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuildingContext;
import hu.blackbelt.judo.meta.jql.jqldsl.FunctionCall;
import hu.blackbelt.judo.meta.jql.jqldsl.FunctionedExpression;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlExpression;
import hu.blackbelt.judo.meta.jql.jqldsl.NavigationExpression;

public class FeatureNameProposalProvider extends AbstractProposalProvider<ExpressionProposalProviderContext> {

    public FeatureNameProposalProvider(EObject model, ExpressionProposalProviderContext context) {
        super(model, context);
    }

    @Override
    public List<Proposal> getProposals() {
        List<Proposal> result = new ArrayList<>();
        EObject featureContainer = xtextModel.eContainer();
        JqlExpressionBuildingContext variableResolver = new JqlExpressionBuildingContext();
        context.addLambdaVariablesToScope(xtextModel, variableResolver);
        if (featureContainer instanceof NavigationExpression) {
            NavigationExpression copy = (NavigationExpression) EcoreUtil.copy(featureContainer);
            // the last feature will be null, as this is what we're currently completing
            copy.getFeatures().remove(copy.getFeatures().get(copy.getFeatures().size() - 1));
            // Now the NavigationExpression refers to an entity, where we want to find
            // possible completions
            Expression expression = context.createExpression(copy, variableResolver);
            result.addAll(new FeatureProposalCollector().getProposals(context, expression));
        } else if (featureContainer instanceof FunctionCall) {
            // the last feature will be null, as this is what we're currently completing
            FunctionCall functionCall = (FunctionCall) featureContainer;
            FunctionCall functionCallCopy = AbstractProposalProviderContext
                    .replaceAncestorWithCopy(FunctionedExpression.class, functionCall);
            functionCallCopy.getFeatures().remove(functionCallCopy.getFeatures().size() - 1);
            Expression expression = context
                    .createExpression((JqlExpression) EcoreUtil.getRootContainer(functionCallCopy), variableResolver);
            result.addAll(new FeatureProposalCollector().getProposals(context, expression));
        }
        context.popLambdaVariablesFromScope(variableResolver);

        return result;

    }

}
