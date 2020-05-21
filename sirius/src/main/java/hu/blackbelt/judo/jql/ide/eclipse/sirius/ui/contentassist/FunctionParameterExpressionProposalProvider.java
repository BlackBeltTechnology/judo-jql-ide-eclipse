package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.emf.ecore.EObject;

import hu.blackbelt.judo.meta.jql.jqldsl.FunctionParameter;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlFunction;

public class FunctionParameterExpressionProposalProvider
		extends AbstractProposalProvider<ExpressionProposalProviderContext> {

	public FunctionParameterExpressionProposalProvider(EObject model, ExpressionProposalProviderContext context) {
		super(model, context);
	}

	@Override
	public List<Proposal> getProposals() {
		List<Proposal> proposals = new ArrayList<>();
		JqlFunction function = null;
		if (xtextModel instanceof FunctionParameter) {
			FunctionParameter functionParameter = (FunctionParameter) xtextModel;
			function = (JqlFunction) functionParameter.eContainer();
		} else if (xtextModel instanceof JqlFunction) {
			function = (JqlFunction) xtextModel;
		}
		if (function != null) {
			if (function.getLambdaArgument() != null) {
				proposals.add(new Proposal.Builder().withText(function.getLambdaArgument()).withPriority(Proposal.MAX_PRIORITY).build());
			}
		}
		return proposals;
	}

}
