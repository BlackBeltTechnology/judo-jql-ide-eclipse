package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider.Proposal;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.expression.builder.jql.ExpressionBuildingVariableResolver;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuildingContext;
import hu.blackbelt.judo.meta.jql.jqldsl.FunctionCall;
import hu.blackbelt.judo.meta.jql.jqldsl.FunctionedExpression;

public class FunctionProposalCollector {

	public static final String FORMAT = "<b>%s</b> : %s</i><br><br>%s";

	protected ExpressionBuildingVariableResolver variableResolver;
	
	protected ExpressionFunctionProposals expressionFunctionProposals = new ExpressionFunctionProposals();

	public FunctionProposalCollector() {
		this.variableResolver = new JqlExpressionBuildingContext();
	}
	
	public FunctionProposalCollector(ExpressionBuildingVariableResolver variableResolver) {
		this.variableResolver = variableResolver; 
	}

	public List<Proposal> getProposals(ExpressionProposalProviderContext context, FunctionCall functionCall) {
		List<Proposal> proposals = new ArrayList<>();
		context.addLambdaVariablesToScope(functionCall, variableResolver);
		FunctionedExpression copy = AbstractProposalProviderContext.deleteFromParentCopy(FunctionedExpression.class, functionCall);
		Expression operandExpression = context.createExpression(copy, variableResolver);
		for (FunctionProposal function : getFunctions(operandExpression)) {
			proposals.add(new Proposal.Builder().withText(function.getCompletion())
					.withDisplayText(function.getDisplay()).withAdditionalInfo(function.getHtmlDescription()).build());
		}
		context.popLambdaVariablesFromScope(variableResolver);
		return proposals;
	}

	protected List<FunctionProposal> getFunctions(Expression operandExpression) {
		return expressionFunctionProposals.getFunctionsForExpression(operandExpression);
	}

}
