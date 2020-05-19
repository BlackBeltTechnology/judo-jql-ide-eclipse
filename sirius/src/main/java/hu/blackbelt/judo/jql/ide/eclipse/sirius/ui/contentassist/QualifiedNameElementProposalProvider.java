package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import org.eclipse.emf.common.util.EList;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;

import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.Namespace;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.expression.TypeName;
import hu.blackbelt.judo.meta.jql.jqldsl.NavigationExpression;
import hu.blackbelt.judo.meta.jql.jqldsl.QualifiedName;

public class QualifiedNameElementProposalProvider extends AbstractProposalProvider<ExpressionProposalProviderContext> {

	public QualifiedNameElementProposalProvider(EObject model, ExpressionProposalProviderContext context) {
		super(model, context);

	}

	@Override
	public List<Proposal> getProposals() {
		List<Proposal> result = new ArrayList<>();
		if (xtextModel instanceof NavigationExpression) {
			// we are completing a navigation, actually beginning of a qualified name
			// the qName in the navigation expression is not yet valid, so we must ignore or
			// continue
			return startQualifiedName();
		} else if (xtextModel instanceof QualifiedName) {
			// we are completing a qualified name segment
			QualifiedName qName = (QualifiedName) xtextModel;
			result.addAll(new NamespaceElementProposalCollector().getProposals(context, qName));
		} else if (xtextModel == null) {
			// we are at the beginning
			result.addAll(startQualifiedName());
		}
		return result;
	}

	private List<Proposal> startQualifiedName() {
		List<Proposal> topLevelElements = new ArrayList<>();
		topLevelElements.add(new Proposal.Builder().withText("self").build());
		Stream<EntityType> allContents = EsmUtils.getAllContents(context.getEsmModel(), EntityType.class);
		allContents.forEach(entity -> topLevelElements.add(new Proposal.Builder().withText(entity.getName()).build()));
		topLevelElements.add(new Proposal.Builder().withText(context.getEsmModel().getName()).build());
		return topLevelElements;
	}

}
