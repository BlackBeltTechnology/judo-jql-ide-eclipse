package hu.blackbelt.judo.jql.ide.eclipse.sirius.model;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.UUID;
import java.util.function.Function;

import hu.blackbelt.judo.meta.expression.builder.jql.*;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;

import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.expression.TypeName;
import hu.blackbelt.judo.meta.expression.adapters.esm.EsmModelAdapter;
import hu.blackbelt.judo.meta.expression.support.ExpressionModelResourceSupport;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlExpression;

public class ExpressionBuilderProvider {

	protected JqlExpressionBuilder expressionBuilder;

	protected EsmModelAdapter modelAdapter;

	public ExpressionBuilderProvider(EObject currentModelElement, boolean resolveDerived) {
		this(currentModelElement, e -> new EsmModelAdapter(e, e), resolveDerived);
	}

	public ExpressionBuilderProvider(EObject currentModelElement, Function<ResourceSet, EsmModelAdapter> esmModelProviderForResource, boolean resolveDerived) {
		if (modelAdapter == null) {
			ResourceSet esmResourceSet = currentModelElement.eResource().getResourceSet();
			ExpressionModelResourceSupport expressionModelResourceSupport = ExpressionModelResourceSupport
					.expressionModelResourceSupportBuilder().uri(URI.createURI("urn:sirius.judo-meta-expression"))
					.build();

			synchronized (esmResourceSet) {
				modelAdapter = esmModelProviderForResource.apply(esmResourceSet);
			}
			expressionBuilder = new JqlExpressionBuilder(modelAdapter, expressionModelResourceSupport.getResource());
			expressionBuilder.setResolveDerived(resolveDerived);
		}
	}

	public JqlExpressionBuilder getExpressionBuilder() {
		return expressionBuilder;
	}

	public Expression createExpression(EntityType currentEntity, JqlExpression jqlExpression) {
		return expressionBuilder.createExpression(CreateExpressionArguments.builder()
																		   .withClazz(currentEntity)
																		   .withJqlExpression(jqlExpression)
																		   .build()
		);
	}

	public Expression createExpression(EntityType currentEntity, JqlExpression jqlExpression, ExpressionBuildingVariableResolver context) {
		return expressionBuilder.createExpression(CreateExpressionArguments.builder()
																		   .withClazz(currentEntity)
																		   .withJqlExpression(jqlExpression)
																		   .withContext(context)
																		   .build()
		);
	}


	public EsmModelAdapter getModelAdapter() {
		return modelAdapter;
	}

	public TypeName getTypeName(NamespaceElement namespaceElement) {
		return modelAdapter.buildTypeName(namespaceElement).get();
	}

}
