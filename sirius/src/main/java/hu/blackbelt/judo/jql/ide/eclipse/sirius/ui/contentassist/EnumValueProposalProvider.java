package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.emf.ecore.EObject;

import hu.blackbelt.judo.meta.esm.type.EnumerationMember;
import hu.blackbelt.judo.meta.esm.type.EnumerationType;
import hu.blackbelt.judo.meta.expression.TypeName;
import hu.blackbelt.judo.meta.jql.jqldsl.NavigationExpression;

public class EnumValueProposalProvider extends AbstractProposalProvider<ExpressionProposalProviderContext> {

	public EnumValueProposalProvider(EObject model, ExpressionProposalProviderContext context) {
		super(model, context);
	}

	@Override
	public List<Proposal> getProposals() {
		List<Proposal> proposals = new ArrayList<>();
		if (xtextModel instanceof NavigationExpression) {
			NavigationExpression navigation = (NavigationExpression) xtextModel;
			TypeName enumTypeName = context.getTypeName(navigation.getQName());
			context.getExpressionModelAdapter().get(enumTypeName).ifPresent(ne -> {
				EnumerationType enumType = (EnumerationType) ne;
				for (EnumerationMember enumMember : enumType.getMembers()) {
					String name = enumMember.getName();
					proposals.add(new Proposal.Builder().withText(name).build());
				}
			});
		}
		return proposals;

	}

}
