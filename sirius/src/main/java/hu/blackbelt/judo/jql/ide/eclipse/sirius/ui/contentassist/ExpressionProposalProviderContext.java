package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import java.lang.reflect.InvocationTargetException;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ExpressionBuilderProvider;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.expression.adapters.esm.EsmModelAdapter;
import hu.blackbelt.judo.meta.expression.builder.jql.ExpressionBuildingVariableResolver;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlExpression;

public class ExpressionProposalProviderContext extends AbstractProposalProviderContext {

	protected ExpressionBuilderProvider expressionBuilderProvider;

	public ExpressionProposalProviderContext(ContentAssistContext contentAssistContext) {
		this(contentAssistContext, ExpressionBuilderProvider.class);
	}

	public ExpressionProposalProviderContext(ContentAssistContext contentAssistContext,
			Class<? extends ExpressionBuilderProvider> expressionBuilderProviderClass) {
		super(contentAssistContext);
		try {
			expressionBuilderProvider = expressionBuilderProviderClass.getConstructor(EObject.class)
					.newInstance(getCurrentEntity());
		} catch (InstantiationException | IllegalAccessException | IllegalArgumentException | InvocationTargetException
				| NoSuchMethodException | SecurityException e) {
			throw new RuntimeException(e);
		}
	}

	protected Expression createExpression(JqlExpression jqlExpression) {
		try {
			return expressionBuilderProvider.createExpression(getCurrentEntity(), jqlExpression);
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	public Expression createExpression(JqlExpression jqlExpression,
			ExpressionBuildingVariableResolver variableResolver) {
		return expressionBuilderProvider.createExpression(getCurrentEntity(), jqlExpression, variableResolver);
	}

	@Override
	public EsmModelAdapter getExpressionModelAdapter() {
		return expressionBuilderProvider.getModelAdapter();
	}

}
