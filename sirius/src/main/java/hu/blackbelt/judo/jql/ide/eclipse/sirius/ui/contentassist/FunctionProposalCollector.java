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

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider.Proposal;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.expression.builder.jql.ExpressionBuildingVariableResolver;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuildingContext;
import hu.blackbelt.judo.meta.jql.jqldsl.FunctionCall;
import hu.blackbelt.judo.meta.jql.jqldsl.FunctionedExpression;

import java.util.ArrayList;
import java.util.List;

public class FunctionProposalCollector {

    public static final String FORMAT = "<b>%s</b> : %s</i><br><br>%s";

    protected ExpressionBuildingVariableResolver variableResolver;

    protected ExpressionFunctionProposals expressionFunctionProposals;

    protected ExpressionProposalProviderContext expressionProposalProviderContext;

    public FunctionProposalCollector(ExpressionProposalProviderContext context) {
        this(new JqlExpressionBuildingContext(), context);
    }

    public FunctionProposalCollector(ExpressionBuildingVariableResolver variableResolver, ExpressionProposalProviderContext context) {
        this.variableResolver = variableResolver;
        this.expressionProposalProviderContext = context;
        expressionFunctionProposals = new ExpressionFunctionProposals(context);
    }

    public List<Proposal> getProposals(FunctionCall functionCall) {
        List<Proposal> proposals = new ArrayList<>();
        expressionProposalProviderContext.addLambdaVariablesToScope(functionCall, variableResolver);
        FunctionedExpression copy = AbstractProposalProviderContext.deleteFromParentCopy(FunctionedExpression.class, functionCall);
        Expression operandExpression = expressionProposalProviderContext.createExpression(copy, variableResolver);
        for (FunctionProposal function : getFunctions(operandExpression)) {
            proposals.add(new Proposal.Builder().withText(function.getCompletion())
                    .withDisplayText(function.getDisplay()).withAdditionalInfo(function.getHtmlDescription()).build());
        }
        expressionProposalProviderContext.popLambdaVariablesFromScope(variableResolver);
        return proposals;
    }

    protected List<FunctionProposal> getFunctions(Expression operandExpression) {
        return expressionFunctionProposals.getFunctionsForExpression(operandExpression);
    }

}
