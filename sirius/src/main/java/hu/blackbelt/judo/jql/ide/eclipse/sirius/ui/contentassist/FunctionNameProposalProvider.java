package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.emf.ecore.EObject;

import hu.blackbelt.judo.meta.expression.CollectionExpression;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.expression.OrderedCollectionExpression;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuildingContext;
import hu.blackbelt.judo.meta.jql.jqldsl.FunctionCall;
import hu.blackbelt.judo.meta.jql.jqldsl.FunctionedExpression;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlFunction;

public class FunctionNameProposalProvider extends AbstractProposalProvider<ExpressionProposalProviderContext> {

	public FunctionNameProposalProvider(EObject model, ExpressionProposalProviderContext context) {
		super(model, context);
	}

	@Override
	public List<Proposal> getProposals() {
		List<Proposal> proposals = new ArrayList<>();
		if (xtextModel instanceof FunctionCall) {
			FunctionCall functionCall = (FunctionCall) xtextModel;
			addProposals(proposals, functionCall);
		} else if (xtextModel instanceof JqlFunction) {
			addProposals(proposals, (FunctionCall) xtextModel.eContainer());
		}
		return proposals;
	}

	private void addProposals(List<Proposal> proposals, FunctionCall functionCall) {
		JqlExpressionBuildingContext variableResolver = new JqlExpressionBuildingContext();
		context.addLambdaVariablesToScope(functionCall, variableResolver);
		FunctionedExpression copy = AbstractProposalProviderContext.deleteFromParentCopy(FunctionedExpression.class, functionCall);
		Expression operandExpression = context.createExpression(copy, variableResolver);
		proposals.addAll(new FunctionProposalCollector().getProposals(context, operandExpression));
	}
	
}
