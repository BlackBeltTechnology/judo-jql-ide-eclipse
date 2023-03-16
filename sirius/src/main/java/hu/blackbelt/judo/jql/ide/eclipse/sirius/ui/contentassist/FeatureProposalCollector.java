package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

/*-
 * #%L
 * Judo :: Jql :: Model :: JQL IDE Sirius Integration
 * %%
 * Copyright (C) 2018 - 2023 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.eclipse.emf.ecore.EObject;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider.Proposal;
import hu.blackbelt.judo.meta.esm.namespace.NamedElement;
import hu.blackbelt.judo.meta.esm.runtime.EsmUtils;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.MemberType;
import hu.blackbelt.judo.meta.esm.structure.PrimitiveTypedElement;
import hu.blackbelt.judo.meta.esm.structure.ReferenceTypedElement;
import hu.blackbelt.judo.meta.esm.structure.TransferObjectType;
import hu.blackbelt.judo.meta.expression.CollectionExpression;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.expression.ObjectExpression;

public class FeatureProposalCollector {

    public static final int PRIORITY_ATTRIBUTE = 100;
    public static final int PRIORITY_RELATION = 50;

    public List<Proposal> getProposals(ExpressionProposalProviderContext proposalProvider, Expression expression) {
        List<Proposal> result = new ArrayList<>();
        if (expression instanceof ObjectExpression) {
            ObjectExpression objectExpression = (ObjectExpression) expression;
            TransferObjectType objectType = (TransferObjectType)objectExpression.getObjectType(proposalProvider.getExpressionModelAdapter());
            result.addAll(getRelations(objectType));
            result.addAll(getAttributes(objectType));
        } else if (expression instanceof CollectionExpression) {
            CollectionExpression collectionExpression = (CollectionExpression) expression;
            result.addAll(getRelations((TransferObjectType)collectionExpression.getObjectType(proposalProvider.getExpressionModelAdapter())));
        }
        return result;
    }

    private List<Proposal> getAttributes(TransferObjectType objectType) {
        return EsmUtils.getAllDataMembers(objectType).stream()
                .map(elem -> new Proposal.Builder()
                        .withText(((NamedElement) elem).getName())
                        .withDisplayText(getDisplayText((NamedElement)elem))
                        .withImage(getImage(elem))
                        .withPriority(PRIORITY_ATTRIBUTE)
                        .build())
                .collect(Collectors.toList());
    }

    private List<Proposal> getRelations(TransferObjectType objectType) {
        return EsmUtils.getAllRelationFeatures(objectType).stream()
                .map(elem -> new Proposal.Builder()
                        .withText(((NamedElement) elem).getName())
                        .withDisplayText(getDisplayText((NamedElement)elem))
                        .withImage(getImage(elem))
                        .withPriority(PRIORITY_RELATION)
                        .build())
                .collect(Collectors.toList());
    }

    private String getImage(EObject elem) {
        String image = null;
        if (elem instanceof DataMember) {
            if (MemberType.DERIVED.equals(((DataMember)elem).getMemberType())) {
                image = "attribute_ro.png";
            } else {
                image = "attribute.png";
            }
        }
        return image;
    }

    private String getDisplayText(NamedElement elem) {
        if (elem instanceof PrimitiveTypedElement) {
            return elem.getDisplayLabel();
        } else if (elem instanceof ReferenceTypedElement) {
            ReferenceTypedElement rte = (ReferenceTypedElement) elem;
            return elem.getName() + " : " + rte.getTarget().getName() + " " + rte.getCardinalityLabel();
        } else {
            return elem.getName();
        }
    }

}
