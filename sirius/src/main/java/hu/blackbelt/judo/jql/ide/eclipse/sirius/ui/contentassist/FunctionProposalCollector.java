package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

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
