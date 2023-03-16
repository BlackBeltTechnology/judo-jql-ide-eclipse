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
