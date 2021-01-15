package hu.blackbelt.judo.jql.ide.eclipse.sirius.internal;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import org.eclipse.eef.EEFControlDescription;
import org.eclipse.eef.EEFCustomWidgetDescription;
import org.eclipse.eef.core.api.EditingContextAdapter;
import org.eclipse.eef.ide.ui.api.widgets.IEEFLifecycleManager;
import org.eclipse.eef.ide.ui.api.widgets.IEEFLifecycleManagerProvider;
import org.eclipse.sirius.common.interpreter.api.IInterpreter;
import org.eclipse.sirius.common.interpreter.api.IVariableManager;

public class JqlSiriusEefLifecycleManagerProvider implements IEEFLifecycleManagerProvider {

	private static final Set<String> EXPRESSION_WIDGET_IDS = new HashSet<>(
			Arrays.asList("getterExpression", "defaultExpression", "rangeExpression", "filterExpression", "isActiveExpression"));

	@Override
	public boolean canHandle(EEFControlDescription controlDescription) {
		return controlDescription instanceof EEFCustomWidgetDescription 
				&& controlDescription.getIdentifier() != null 
				&& isExpressionIdentifier(controlDescription.getIdentifier());
	}
	
	public static boolean isExpressionIdentifier(String identifier) {
		return EXPRESSION_WIDGET_IDS.stream().anyMatch(id -> identifier.toLowerCase().endsWith(id.toLowerCase()));
	}

	@Override
	public IEEFLifecycleManager getLifecycleManager(EEFControlDescription controlDescription,
			IVariableManager variableManager, IInterpreter interpreter, EditingContextAdapter editingContextAdapter) {
		EEFCustomWidgetDescription description = (EEFCustomWidgetDescription) controlDescription;
		return new JqlSiriusEefLifecycleManager(description, variableManager, interpreter, editingContextAdapter);
	}

}
