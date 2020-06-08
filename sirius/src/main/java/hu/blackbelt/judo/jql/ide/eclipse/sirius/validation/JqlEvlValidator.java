package hu.blackbelt.judo.jql.ide.eclipse.sirius.validation;

import java.util.List;
import java.util.stream.Collectors;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.ResourceSet;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.model.ResourceHelper;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.expression.adapters.esm.EsmModelAdapter;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuilder;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuildingError;
import hu.blackbelt.judo.meta.expression.support.ExpressionModelResourceSupport;
import hu.blackbelt.judo.meta.jql.jqldsl.JqlExpression;
import hu.blackbelt.judo.meta.jql.runtime.JqlParseException;
import hu.blackbelt.judo.meta.jql.runtime.JqlParser;

public class JqlEvlValidator {

	private final JqlParser jqlParser = new JqlParser();

	private JqlExpressionBuildingValidator jqlExpressionBuildingValidator = new JqlExpressionBuildingValidator();

	public JqlEvlValidator() {

	}

	public String isOk(Object param) {
		String errors = null;
		if (param instanceof DataMember) {
			DataMember dataMember = ((DataMember) param);
			if (MemberType.DERIVED.equals(dataMember.getMemberType())) {
				String getterExpression = dataMember.getGetterExpression();
				try {
					JqlExpression jqlExpression = jqlParser.parseString(getterExpression);
					List<JqlExpressionBuildingError> buildingErrors = jqlExpressionBuildingValidator
							.collectExpressionBuildingErrors(jqlExpression, 
									ResourceHelper.getMappedEntityType(ResourceHelper.getCurrentTransferObject(dataMember)),
									dataMember, true);
					if (!buildingErrors.isEmpty()) {
						errors = buildingErrors.toString();
					}
				} catch (JqlParseException e) {
					errors = e
							.getErrors().stream().map(diagnostic -> String.format("%s at %s:%s",
									diagnostic.getMessage(), diagnostic.getLine(), diagnostic.getColumn()))
							.collect(Collectors.joining(", "));
				} catch (Exception e) {
					errors = e.getMessage();
				}
			}
		}
		return errors;
	}

}
