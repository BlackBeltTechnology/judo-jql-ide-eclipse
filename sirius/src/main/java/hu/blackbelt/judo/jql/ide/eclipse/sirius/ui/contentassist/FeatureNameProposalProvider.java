package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.util.EcoreUtil;

import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.expression.CollectionExpression;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.expression.ObjectExpression;
import hu.blackbelt.judo.meta.expression.TypeName;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuildingContext;
import hu.blackbelt.judo.meta.expression.constant.Instance;
import hu.blackbelt.judo.meta.expression.constant.util.builder.InstanceBuilder;
import hu.blackbelt.judo.meta.jql.jqldsl.FunctionCall;
import hu.blackbelt.judo.meta.jql.jqldsl.FunctionedExpression;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlExpression;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlFunction;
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

		return result;

	}

}
