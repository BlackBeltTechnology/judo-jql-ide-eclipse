package hu.blackbelt.judo.jql.ide.eclipse.sirius.runtime.eef.ui;

import org.eclipse.eef.core.api.EditingContextAdapter;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.jface.text.IDocumentExtension4;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.StyledText;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.xtext.ui.editor.embedded.EmbeddedEditor;
import org.eclipse.xtext.ui.editor.embedded.EmbeddedEditorFactory;
import org.eclipse.xtext.ui.editor.embedded.EmbeddedEditorModelAccess;

import com.google.inject.Inject;
import com.google.inject.Injector;

import hu.blackbelt.judo.meta.esm.structure.DataFeature;
import hu.blackbelt.judo.meta.esm.structure.DataMember;
import hu.blackbelt.judo.meta.esm.structure.OneWayRelationMember;
import hu.blackbelt.judo.meta.esm.structure.RelationFeature;
import hu.blackbelt.judo.meta.esm.structure.StaticData;
import hu.blackbelt.judo.meta.esm.structure.StaticNavigation;

public class JqlSiriusWidget {

	@Inject
	private EmbeddedEditorFactory embeddedEditorFactory;

	private Injector injector;
	private int lineCount = 5;

	private EmbeddedEditor editor;
	private EmbeddedEditorModelAccess editorAccess;
	private JqlSiriusEditedResourceProvider editedResourceProvider;
	private EObject self;
	private EditingContextAdapter editingContextAdapter;


	private long modificationStamp = IDocumentExtension4.UNKNOWN_MODIFICATION_STAMP;

	public JqlSiriusWidget(EObject self, Composite parent, Injector injector, 
			EditingContextAdapter editingContextAdapter) {
		this.self = self;
		this.injector = injector;
		this.editingContextAdapter = editingContextAdapter;

		editingContextAdapter.performModelChange( () -> {

			if (self instanceof RelationFeature) {
				RelationFeature relation = (RelationFeature) self;
				if (relation.getDefaultExpression() == null) {
					relation.setDefaultExpression("");					
				}
				if (relation.getRangeExpression() == null) {
					relation.setRangeExpression("");					
				}
			};

			if (self instanceof DataFeature) {
				DataFeature relation = (DataFeature) self;
				if (relation.getDefaultExpression()== null) {
					relation.setDefaultExpression("");
				}
			};

			if (self instanceof StaticNavigation) {
				StaticNavigation navigation = (StaticNavigation) self;
				if (navigation.getGetterExpression() == null) {
					navigation.setGetterExpression("");					
				}
			} else if (self instanceof StaticData) {
				StaticData staticData = (StaticData) self;
				if (staticData.getGetterExpression() == null) {
					staticData.setGetterExpression("");					
				}
			} else if (self instanceof OneWayRelationMember) {
				OneWayRelationMember relation = (OneWayRelationMember) self;
				if (relation.getGetterExpression() == null) {
					relation.setGetterExpression("");
				}
			} else if (self instanceof DataMember) {
				DataMember relation = (DataMember) self;
				if (relation.getGetterExpression() == null) {
					relation.setGetterExpression("");
				}
			}		
		});

		injector.injectMembers(this);		
		createEditor(parent);
	}

	public void setValue(String newValue) {
		if (newValue != null) {
			this.editorAccess.updateModel(newValue);
			resetDirty();
		}
		
	}

	public void resetDirty() {
		this.modificationStamp = retrieveModificationStamp();
	}

	private long retrieveModificationStamp() {
		return this.editor.getDocument().getModificationStamp();
	}

	public boolean isDirty() {
		return modificationStamp != -1 && modificationStamp != retrieveModificationStamp();
	}

	private void createEditor(Composite parent) {
		editedResourceProvider = new JqlSiriusEditedResourceProvider(self, injector);
		editor = embeddedEditorFactory.newEditor(this.editedResourceProvider).withParent(parent);
		editor.getViewer().setData("self", self);
		StyledText textWidget = editor.getViewer().getTextWidget();
		GridData gridData = new GridData(SWT.FILL, SWT.BEGINNING, true, true);
		gridData.heightHint = lineCount * textWidget.getLineHeight();
		gridData.widthHint = 300;
		gridData.horizontalIndent = 0;
		textWidget.setLayoutData(gridData);
		editorAccess = editor.createPartialEditor(true);
	}

	public Control getControl() {
		return editor != null ? editor.getViewer().getControl() : null;
	}

	public String getText() {
		StyledText textWidget = getTextWidget();
		return textWidget != null ? textWidget.getText() : null;
	}

	public StyledText getTextWidget() {
		return editor != null ? editor.getViewer().getTextWidget() : null;
	}

}
