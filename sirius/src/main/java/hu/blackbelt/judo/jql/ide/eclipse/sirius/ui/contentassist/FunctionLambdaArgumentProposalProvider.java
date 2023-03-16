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
import java.util.Arrays;
import java.util.List;

import org.eclipse.emf.ecore.EObject;

import hu.blackbelt.judo.meta.jql.jqldsl.JqlFunction;

public class FunctionLambdaArgumentProposalProvider extends AbstractProposalProvider<ExpressionProposalProviderContext> {

    private ExpressionFunctionProposals expressionFunctionProposals;

    public List<String> lambdaFuctions = Arrays.asList("sort", "min");

    public FunctionLambdaArgumentProposalProvider(EObject model, ExpressionProposalProviderContext context) {
        super(model, context);
        expressionFunctionProposals = new ExpressionFunctionProposals(context);
    }

    @Override
    public List<Proposal> getProposals() {
        List<Proposal> proposals = new ArrayList<>();
        if (xtextModel instanceof JqlFunction) {
            JqlFunction jqlFunction = (JqlFunction) xtextModel;
            if (expressionFunctionProposals.getLambdaEnabledProposals().stream().map(FunctionProposal::getId).anyMatch(name -> name.equals(jqlFunction.getName().toUpperCase()))) {
            Proposal proposal = new Proposal.Builder()
                    .withText(context.getContentAssistContext().getPrefix().length() == 0 ? "element" : context.getContentAssistContext().getPrefix())
                    .withPriority(Proposal.MAX_PRIORITY)
                    .build();
            proposals.add(proposal);
            }
        }
        return proposals;
    }
}
