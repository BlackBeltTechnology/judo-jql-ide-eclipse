package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.eclipse.emf.ecore.EObject;

import hu.blackbelt.judo.meta.jql.jqldsl.JqlFunction;

public class FunctionLambdaArgumentProposalProvider extends AbstractProposalProvider<ExpressionProposalProviderContext> {

	private ExpressionFunctionProposals expressionFunctionProposals;
	
	public List<String> lambdaFuctions = Arrays.asList("sort", "min");

	public FunctionLambdaArgumentProposalProvider(EObject model, ExpressionProposalProviderContext context) {
		super(model, context);
		expressionFunctionProposals = new ExpressionFunctionProposals(context);
	}

	@Override
	public List<Proposal> getProposals() {
		List<Proposal> proposals = new ArrayList<>();
		if (xtextModel instanceof JqlFunction) {
			JqlFunction jqlFunction = (JqlFunction) xtextModel;
			if (expressionFunctionProposals.getLambdaEnabledProposals().stream().map(FunctionProposal::getId).anyMatch(name -> name.equals(jqlFunction.getName().toUpperCase()))) {
			Proposal proposal = new Proposal.Builder()
					.withText(context.getContentAssistContext().getPrefix().length() == 0 ? "element" : context.getContentAssistContext().getPrefix())
					.withPriority(Proposal.MAX_PRIORITY)
					.build();
			proposals.add(proposal);
			}			
		}
		return proposals;
	}
}