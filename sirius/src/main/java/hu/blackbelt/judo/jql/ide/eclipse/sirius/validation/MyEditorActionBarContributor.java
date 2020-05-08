package hu.blackbelt.judo.jql.ide.eclipse.sirius.validation;

import org.eclipse.jface.action.Action;
import org.eclipse.jface.action.IToolBarManager;
import org.eclipse.sirius.tree.ui.tools.internal.editor.DTreeActionBarContributor;
import org.eclipse.sirius.tree.ui.tools.internal.editor.actions.EditorCreateTreeItemMenuAction;

public class MyEditorActionBarContributor extends DTreeActionBarContributor  {

	@Override
	public void addCreateTreeItemMenu(EditorCreateTreeItemMenuAction editorCreateLineMenuAction) {
		
	}
	
	@Override
	public void contributeToToolBar(IToolBarManager toolBarManager) {
			super.contributeToToolBar(toolBarManager);
			toolBarManager.add(new Action("Open in diagram") {
			});
	}
	
}
