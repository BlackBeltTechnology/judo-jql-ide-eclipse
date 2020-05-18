package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ExpressionBuilderProvider;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.expression.adapters.esm.EsmModelAdapter;
import hu.blackbelt.judo.meta.expression.builder.jql.ExpressionBuildingVariableResolver;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlExpression;

public abstract class AbstractExpressionProposalProvider extends AbstractProposalProvider {

	protected ExpressionBuilderProvider expressionBuilderProvider;

	public AbstractExpressionProposalProvider(EObject model, ContentAssistContext context) {
		super(model, context);
		expressionBuilderProvider = new ExpressionBuilderProvider(currentEntity);
	}
	
	public AbstractExpressionProposalProvider(EObject model, ContentAssistContext context, ExpressionBuilderProvider expressionBuilderProvider) {
		super(model, context);
		this.expressionBuilderProvider = expressionBuilderProvider;
	}



	protected Expression createExpression(JqlExpression jqlExpression) {
		return expressionBuilderProvider.createExpression(currentEntity, jqlExpression);
	}
	
	public Expression createExpression(JqlExpression jqlExpression, ExpressionBuildingVariableResolver context) {
		return expressionBuilderProvider.createExpression(currentEntity, jqlExpression, context);
	}


	public EsmModelAdapter getExpressionModelAdapter() {
		return expressionBuilderProvider.getModelAdapter();
	}

}
