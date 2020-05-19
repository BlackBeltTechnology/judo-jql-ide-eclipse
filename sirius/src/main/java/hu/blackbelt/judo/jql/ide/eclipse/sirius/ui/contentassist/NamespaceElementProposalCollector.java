package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.eclipse.emf.common.util.EList;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider.Proposal;
import hu.blackbelt.judo.meta.esm.measure.Measure;
import hu.blackbelt.judo.meta.esm.namespace.Model;
import hu.blackbelt.judo.meta.esm.namespace.Namespace;
import hu.blackbelt.judo.meta.esm.namespace.NamespaceElement;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.EntityType;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.esm.type.Primitive;
import hu.blackbelt.judo.meta.expression.TypeName;
import hu.blackbelt.judo.meta.jql.jqldsl.QualifiedName;

public class NamespaceElementProposalCollector {

	public List<Proposal> getProposals(ExpressionProposalProviderContext context, QualifiedName qName) {
		List<Proposal> result = new ArrayList<>();
		EList<String> namespaceElements = qName.getNamespaceElements();
		if (namespaceElements.size() != 0) {
			Optional<Namespace> namespaceOptional = Optional.empty();
			if (namespaceElements.size() == 1) {
				// add model name to completion
				if (context.getEsmModel().getName().equals(namespaceElements.get(0))) {
					namespaceOptional = Optional.of(context.getEsmModel());
				}
			} else {
				// find the namespace
				Optional<? extends NamespaceElement> optional = context.getExpressionModelAdapter()
						.get(context.getTypeName(namespaceElements));
				namespaceOptional = optional.filter(ne -> ne instanceof Namespace).map(ne -> (Namespace) ne);
			}
			// add all elements from the namespace
			if (namespaceOptional.isPresent()) {
				Namespace namespace = namespaceOptional.get();
				List<NamespaceElement> elementsToAdd = new ArrayList<>(namespace.getElements());
				int i = 0;
				while (i < elementsToAdd.size()) {
					NamespaceElement elementToAdd = elementsToAdd.get(i);
					if (elementToAdd instanceof hu.blackbelt.judo.meta.esm.namespace.Package
							|| elementToAdd instanceof EntityType || elementToAdd instanceof TransferObjectType 
							|| elementToAdd instanceof Primitive) {
						int priority;
						TypeName typeName = context.getExpressionModelAdapter().getTypeName(elementToAdd).get();
						priority = 100 - typeName.getNamespace().split("::").length;
						String displayText = elementToAdd.getFQName();
						String namespaceString;
						if (namespace instanceof Model) {
							namespaceString = ((Model)namespace).getName();
						} else {
							namespaceString = EsmUtils
								.getNamespaceElementFQName((NamespaceElement) namespace);
						}
						String text = displayText.replaceAll(namespaceString + "::", "");
						result.add(new Proposal.Builder().withDisplayText(displayText).withText(text)
								.withPriority(priority).build());

					}
					if (elementToAdd instanceof Namespace) {
						elementsToAdd.addAll(((Namespace) elementToAdd).getElements());
					}
					i++;
				}
			}
		} else {
			result.add(new Proposal.Builder().withText(context.getEsmModel().getName()).build());
		}
		return result;
	}


}

