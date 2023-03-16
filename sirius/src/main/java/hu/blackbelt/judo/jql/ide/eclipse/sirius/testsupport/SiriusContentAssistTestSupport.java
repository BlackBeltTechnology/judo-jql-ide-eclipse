package hu.blackbelt.judo.jql.ide.eclipse.sirius.testsupport;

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
import java.util.function.BiFunction;

import org.eclipse.emf.ecore.EObject;
import org.eclipse.jface.dialogs.Dialog;
import org.eclipse.jface.text.contentassist.ICompletionProposal;
import org.eclipse.jface.text.templates.TemplateProposal;
import org.eclipse.jface.viewers.IStructuredContentProvider;
import org.eclipse.jface.viewers.ListViewer;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.StyledText;
import org.eclipse.swt.events.KeyEvent;
import org.eclipse.swt.events.KeyListener;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.ui.PlatformUI;
import org.eclipse.xtext.ui.editor.contentassist.ConfigurableCompletionProposal;

import hu.blackbelt.judo.meta.esm.namespace.Model;

public class SiriusContentAssistTestSupport {

    private Model model;
    private EObject currentElement;

    public SiriusContentAssistTestSupport(Model model) {
        this.model = model;
    }

    public Model getModel() {
        return model;
    }

    public EObject getCurrentElement() {
        return currentElement;
    }

    public void setCurrentElement(EObject currentElement) {
        this.currentElement = currentElement;
    }

    public static class InteractiveDialog extends Dialog {

        private BiFunction<String, Integer, List<ICompletionProposal>> completionListSupplier;

        public InteractiveDialog(BiFunction<String, Integer, List<ICompletionProposal>> completionListSupplier) {
            super(PlatformUI.getWorkbench().getActiveWorkbenchWindow().getShell());
            this.completionListSupplier = completionListSupplier;
        }

        @Override
        protected Control createDialogArea(Composite parent) {
            Composite area = (Composite) super.createDialogArea(parent);
            Composite container = new Composite(area, SWT.NONE);
            container.setLayout(new GridLayout(1, false));
            container.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true, 1, 1));
            StyledText textArea = new StyledText(container, SWT.MULTI | SWT.BORDER);
            textArea.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true, 1, 1));
            ListViewer listViewer = new ListViewer(container);
            listViewer.getControl().setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true, 1, 1));
            IStructuredContentProvider contentProvider = new IStructuredContentProvider() {

                public Object[] getElements(Object inputElement) {
                    List<ICompletionProposal> proposals = (List<ICompletionProposal>) inputElement;
                    List<String> results = new ArrayList<>();
                    for (ICompletionProposal p : proposals) {
                        if (p instanceof ConfigurableCompletionProposal) {
                            ConfigurableCompletionProposal proposal = (ConfigurableCompletionProposal) p;
                            String replacedString = "";
                            boolean empty = textArea.getText().length() == 0 || proposal.getReplacementLength() == 0;
                            if (!empty) {
                                replacedString = textArea.getText(proposal.getReplacementOffset(),
                                        proposal.getReplacementOffset() + proposal.getReplacementLength() - 1);
                            }
                            StringBuilder proposalStringBuilder = new StringBuilder();
                            proposalStringBuilder.append(proposal.getReplacementString());
                            proposalStringBuilder.insert(proposal.getCursorPosition(), "|");
                            String result = proposal.getDisplayString() + " -> " + replacedString + "["
                                    + proposalStringBuilder.toString() + "]";
                            results.add(result);
                        } else if (p instanceof TemplateProposal) {
                            TemplateProposal templateProposal = (TemplateProposal) p;
                            results.add(templateProposal.getDisplayString());
                        }
                    }
                    return results.toArray();
                }

            };

            listViewer.setContentProvider(contentProvider);

            Runnable runnable = () -> listViewer
                    .setInput(completionListSupplier.apply(textArea.getText(), textArea.getCaretOffset()));

            textArea.addKeyListener(new KeyListener() {

                public void keyReleased(KeyEvent e) {
                    if (e.keyCode == 32 && (e.stateMask | SWT.CONTROL) != 0) {
                        runnable.run();
                    }
                }

                public void keyPressed(KeyEvent e) {
                };

            });

            listViewer.setInput(completionListSupplier.apply("", 0));
            return container;
        }

        @Override
        protected boolean isResizable() {
            return true;
        }

        @Override
        protected Point getInitialSize() {
            return new Point(400, 600);
        }

    }

}
