package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import hu.blackbelt.judo.meta.expression.Expression;

public class AbstractFunctionProposals {

	protected Map<Class<? extends Expression>, List<FunctionProposal>> map = new HashMap<>();
	protected Map<String, FunctionProposal> idMap = new HashMap<>();

	protected FunctionProposal addProposal(String id, String completion, String display, Class<? extends Expression> expressionType, String documentation, String returnType) {
		FunctionProposal newProposal = new FunctionProposal(id, completion, display, expressionType, documentation, returnType);
		if (!map.containsKey(expressionType)) {
			map.put(expressionType, new ArrayList<>());
		}
		map.get(expressionType).add(newProposal);
		idMap.put(id,  newProposal);
		return newProposal;
	}
	
	public FunctionProposal byId(String id) {
		return idMap.get(id);
	}
	
	public List<FunctionProposal> getFunctionsForExpression(Expression expression) {
		return map.entrySet().stream().filter(entry -> entry.getKey().isInstance(expression))
				.flatMap(entry -> entry.getValue().stream()).collect(Collectors.toList());
	}

}
