package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;

import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.jql.jqldsl.FunctionCall;
import hu.blackbelt.judo.meta.jql.jqldsl.FunctionedExpression;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlExpression;
import hu.blackbelt.judo.meta.jql.jqldsl.NavigationExpression;

public class FeatureNameProposalProvider extends AbstractProposalProvider<ExpressionProposalProviderContext>  {

	public FeatureNameProposalProvider(EObject model, ExpressionProposalProviderContext context) {
		super(model, context);
	}

	@Override
	public List<Proposal> getProposals() {
		List<Proposal> result = new ArrayList<>();
		EObject featureContainer = xtextModel.eContainer();
		if (featureContainer instanceof NavigationExpression) {
			NavigationExpression copy = (NavigationExpression) EcoreUtil.copy(featureContainer);
			// the last feature will be null, as this is what we're currently completing
			copy.getFeatures().remove(copy.getFeatures().get(copy.getFeatures().size()-1));
			// Now the NavigationExpression refers to an entity, where we want to find possible completions
			Expression expression = context.createExpression(copy);
			result.addAll(new FeatureProposalCollector().getProposals(context, expression));
		} else if (featureContainer instanceof FunctionCall) {
			FunctionCall functionCall = (FunctionCall) featureContainer;
			// the last feature will be null, as this is what we're currently completing
			functionCall.getFeatures().remove(functionCall.getFeatures().size()-1);
			JqlExpression jqlExpression = (JqlExpression) featureContainer.eContainer().eContainer();
			FunctionedExpression copy = (FunctionedExpression) EcoreUtil.copy(jqlExpression);
			Expression expression = context.createExpression(copy);
			result.addAll(new FeatureProposalCollector().getProposals(context, expression));
		}
		
		return result;
		
	}

}
