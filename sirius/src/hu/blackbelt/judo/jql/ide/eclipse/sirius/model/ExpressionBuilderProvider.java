package hu.blackbelt.judo.jql.ide.eclipse.sirius.model;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;

import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.expression.adapters.esm.EsmModelAdapter;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuilder;
import hu.blackbelt.judo.meta.expression.support.ExpressionModelResourceSupport;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlExpression;

public class ExpressionBuilderProvider {

	private JqlExpressionBuilder expressionBuilder;

	private EsmModelAdapter modelAdapter;

	public ExpressionBuilderProvider(EObject currentElem) {
		if (modelAdapter == null) {
			ResourceSet esmResourceSet = currentElem.eResource().getResourceSet();
			ExpressionModelResourceSupport expressionModelResourceSupport = ExpressionModelResourceSupport
					.expressionModelResourceSupportBuilder().uri(URI.createURI("urn:sirius.judo-meta-expression"))
					.build();
			modelAdapter = new EsmModelAdapter(esmResourceSet, esmResourceSet);
			expressionBuilder = new JqlExpressionBuilder<>(modelAdapter, expressionModelResourceSupport.getResource());
		}
	}
	
	public JqlExpressionBuilder getExpressionBuilder() {
		return expressionBuilder;
	}

	public Expression createExpression(EntityType currentEntity, JqlExpression jqlExpression) {
		return expressionBuilder.createExpression(currentEntity, jqlExpression);		
	}
	
	public EsmModelAdapter getModelAdapter() {
		return modelAdapter;
	}

}
