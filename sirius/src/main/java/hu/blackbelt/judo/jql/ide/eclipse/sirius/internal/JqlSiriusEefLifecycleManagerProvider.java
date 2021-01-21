package hu.blackbelt.judo.jql.ide.eclipse.sirius.internal;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.StreamSupport;

import org.eclipse.eef.EEFControlDescription;
import org.eclipse.eef.EEFCustomWidgetDescription;
import org.eclipse.eef.core.api.EditingContextAdapter;
import org.eclipse.eef.ide.ui.api.widgets.IEEFLifecycleManager;
import org.eclipse.eef.ide.ui.api.widgets.IEEFLifecycleManagerProvider;
import org.eclipse.sirius.common.interpreter.api.IInterpreter;
import org.eclipse.sirius.common.interpreter.api.IVariableManager;

public class JqlSiriusEefLifecycleManagerProvider implements IEEFLifecycleManagerProvider {

	@Override
	public boolean canHandle(EEFControlDescription controlDescription) {
		return controlDescription instanceof EEFCustomWidgetDescription 
				&& controlDescription.getIdentifier() != null 
				&& isExpressionIdentifier(controlDescription.getIdentifier());
	}
	
	public static boolean isExpressionIdentifier(String identifier) {
		return Arrays.stream(ExpressionFieldType.values()).anyMatch(type -> identifier.toLowerCase().endsWith(type.getId().toLowerCase()));
	}

	@Override
	public IEEFLifecycleManager getLifecycleManager(EEFControlDescription controlDescription,
			IVariableManager variableManager, IInterpreter interpreter, EditingContextAdapter editingContextAdapter) {
		EEFCustomWidgetDescription description = (EEFCustomWidgetDescription) controlDescription;
		return new JqlSiriusEefLifecycleManager(description, variableManager, interpreter, editingContextAdapter);
	}

}
