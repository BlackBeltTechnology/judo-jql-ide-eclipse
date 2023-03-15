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

import org.eclipse.emf.ecore.EObject;
import org.eclipse.jface.viewers.StyledString;
import org.eclipse.xtext.ui.editor.contentassist.ConfigurableCompletionProposal;
import org.eclipse.xtext.ui.editor.contentassist.ContentAssistContext;
import org.eclipse.xtext.ui.editor.contentassist.ICompletionProposalAcceptor;
import org.eclipse.xtext.ui.editor.contentassist.PrefixMatcher;

import java.util.List;

public abstract class AbstractProposalProvider<T extends AbstractProposalProviderContext> {

    private static final String IMAGE_LOCATION = "platform:/plugin/hu.blackbelt.judo.meta.esm.designer/%s";
    protected T context;
    protected EObject xtextModel;

    public AbstractProposalProvider(EObject model, T context) {
        this.xtextModel = model;
        this.context = context;
    }

    public abstract List<Proposal> getProposals();

    public static void acceptProposals(SiriusJqlDslCompletionProposalFactory completionProposalFactory, AbstractProposalProvider<? extends ExpressionProposalProviderContext> provider, ContentAssistContext context, ICompletionProposalAcceptor acceptor) {
        ContentAssistContext newContext = context;
        for (Proposal proposal : provider.getProposals()) {
            newContext = context.copy().setMatcher(proposal.getPrefixMatcher()).toContext();
            ConfigurableCompletionProposal completionProposal = completionProposalFactory.createCompletionProposal(
                    proposal.getText(), new StyledString(proposal.getDisplayText()),
                    proposal.getImage() != null
                            ? completionProposalFactory.getImageHelper()
                                    .getImage(String.format(IMAGE_LOCATION, proposal.getImage()))
                            : null,
                    proposal.getPriority(newContext.getPrefix()), newContext.getPrefix(), newContext);
            if (completionProposal != null) {
                if (proposal.getAdditionalInfo() != null) {
                    completionProposal.setAdditionalProposalInfo(proposal.getAdditionalInfo());
                }
                completionProposal.setCursorPosition(proposal.getCursorPosition());
                acceptor.accept(completionProposal);
            }
        }
    }

    public static class Proposal {

        public static final int MAX_PRIORITY = 10000;

        private String text;
        private String displayText;
        private int priority;
        private String image;
        private String additionalInfo;
        private int cursorPosition;

        private PrefixMatcher prefixMatcher = new PrefixMatcher() {
            @Override
            public boolean isCandidateMatchingPrefix(String name, String prefix) {
                return name.toLowerCase().contains(prefix.toLowerCase());
            }
        };

        public static class Builder {

            private Proposal proposal = new Proposal();

            public Builder withText(String text) {
                proposal.text = text;
                return this;
            }

            public Builder withDisplayText(String text) {
                proposal.displayText = text;
                return this;
            }

            public Builder withPriority(int priority) {
                proposal.priority = priority;
                return this;
            }

            public Builder withImage(String image) {
                proposal.image = image;
                return this;
            }

            public Builder withAdditionalInfo(String additionalInfo) {
                proposal.additionalInfo = additionalInfo;
                return this;
            }

            public Proposal build() {
                if (proposal.displayText == null) {
                        proposal.displayText = proposal.text;
                }
                int cursorPosition = proposal.text.indexOf('|');
                if (cursorPosition == -1) {
                    cursorPosition = proposal.text.length();
                } else {
                    proposal.text = proposal.text.replaceAll("\\|", "");
                }
                proposal.cursorPosition = cursorPosition;
                proposal.displayText = proposal.displayText.replaceAll("</?.*?>", "");
                return proposal;
            }
        }

        public String getText() {
            return text;
        }

        public String getDisplayText() {
            return displayText;
        }

        // priority is dependent on prefix
        public int getPriority(String prefix) {
            // matches on last qName segments are given higher priority 
            int adjustedPriority = priority;
            int lastSegmentIndex = text.lastIndexOf("::");
            if (lastSegmentIndex > 0) {
                String lastSegment = text.substring(lastSegmentIndex + 2, text.length());
                if (prefix != null && prefixMatcher.isCandidateMatchingPrefix(lastSegment, prefix)) {
                    adjustedPriority += 100;
                }
            }
            return adjustedPriority;
        }

        public String getImage() {
            return image;
        }

        public PrefixMatcher getPrefixMatcher() {
            return prefixMatcher;
        }

        public String getAdditionalInfo() {
            return additionalInfo;
        }

        public int getCursorPosition() {
            return cursorPosition;
        }

        @Override
        public String toString() {
            return getText() + "[" + getDisplayText() + "]";
        }

    }

}
