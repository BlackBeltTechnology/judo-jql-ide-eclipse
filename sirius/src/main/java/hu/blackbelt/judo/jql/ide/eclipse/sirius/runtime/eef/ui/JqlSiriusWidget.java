package hu.blackbelt.judo.jql.ide.eclipse.sirius.runtime.eef.ui;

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
import org.eclipse.emf.transaction.ResourceSetListener;
import org.eclipse.emf.transaction.TransactionalEditingDomain;
import org.eclipse.emf.transaction.util.TransactionUtil;
import org.eclipse.jface.resource.JFaceResources;
import org.eclipse.jface.text.IDocumentExtension4;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.StyledText;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.xtext.ui.editor.embedded.EmbeddedEditor;
import org.eclipse.xtext.ui.editor.embedded.EmbeddedEditorFactory;
import org.eclipse.xtext.ui.editor.embedded.EmbeddedEditorModelAccess;
import org.eclipse.xtext.ui.editor.model.XtextDocument;

import com.google.inject.Inject;
import com.google.inject.Injector;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.validation.SiriusJqlDslValidator;
import hu.blackbelt.judo.meta.jql.validation.JqlDslValidator;

public class JqlSiriusWidget {

    @Inject
    private EmbeddedEditorFactory embeddedEditorFactory;

    private Injector injector;
    private int lineCount = 5;

    private EmbeddedEditor editor;
    private EmbeddedEditorModelAccess editorAccess;
    private JqlSiriusEditedResourceProvider editedResourceProvider;
    private CurrentPropertyCustomization currentPropertyCustomization;

    private long modificationStamp = IDocumentExtension4.UNKNOWN_MODIFICATION_STAMP;

    private Composite parent;

    private JqlSiriusResourceListener jqlSiriusResourceListener;

    public JqlSiriusWidget(CurrentPropertyCustomization currentProperty, Composite parent, Injector injector) {
        this.currentPropertyCustomization = currentProperty;
        this.parent = parent;
        this.injector = injector;
        injector.injectMembers(this);
        createEditor();
    }

    public void setValue(String newValue) {
        if (newValue != null) {
            ((SiriusJqlDslValidator)injector.getInstance(JqlDslValidator.class)).refreshModel();
            this.editorAccess.updateModel(newValue);
            resetDirty();
        }
    }

    public void resetDirty() {
        modificationStamp = retrieveModificationStamp();
    }

    private long retrieveModificationStamp() {
        return editor.getDocument().getModificationStamp();
    }

    public boolean isDirty() {
        return modificationStamp != -1 && modificationStamp != retrieveModificationStamp();
    }

    public boolean isNew() {
        return modificationStamp == -1;
    }

    public void createEditor() {
        if (editor == null) {
            editedResourceProvider = new JqlSiriusEditedResourceProvider(currentPropertyCustomization, injector);
            editor = embeddedEditorFactory.newEditor(this.editedResourceProvider).withParent(parent);
            jqlSiriusResourceListener = new JqlSiriusResourceListener(injector, editor, editedResourceProvider);
            StyledText textWidget = editor.getViewer().getTextWidget();
            GridData gridData = new GridData(SWT.FILL, SWT.BEGINNING, true, true);
            gridData.heightHint = lineCount * textWidget.getLineHeight();
            gridData.widthHint = 300;
            gridData.horizontalIndent = 0;
            textWidget.setLayoutData(gridData);
            textWidget.setFont(JFaceResources.getTextFont());
            editorAccess = editor.createPartialEditor(false);
            TransactionalEditingDomain domain = TransactionUtil.getEditingDomain(currentPropertyCustomization.getCurrentProperty());
            domain.addResourceSetListener(jqlSiriusResourceListener);
        }
    }

    public Control getControl() {
        return editor != null ? editor.getViewer().getControl() : null;
    }

    public String getText() {
        XtextDocument document = getDocument();
        return document == null ? null : document.get();
    }

    public StyledText getTextWidget() {
        return editor != null ? editor.getViewer().getTextWidget() : null;
    }

    public XtextDocument getDocument() {
        return editor == null ? null : editor.getDocument();
    }

    public void dispose() {
        StyledText textWidget = getTextWidget();
        if (textWidget != null) {
            textWidget.dispose();
        }
        if (jqlSiriusResourceListener != null) {
            TransactionalEditingDomain domain = TransactionUtil.getEditingDomain(currentPropertyCustomization.getCurrentProperty());
            if (domain != null) {
                domain.removeResourceSetListener(jqlSiriusResourceListener);
            }
        }

    }

}
