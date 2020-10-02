package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import hu.blackbelt.judo.meta.expression.Expression;

public class FunctionProposal {
	
	private String completion;
	private String display;
	private String documentation;
	private String returnType;
	private String id;
	private Class<? extends Expression> expressionType;

	public FunctionProposal(String id, String completion, String display, Class<? extends Expression> expressionType, String documentation, String returnType) {
		this.id = id;
		this.completion = completion;
		this.display = display;
		this.expressionType = expressionType;
		this.documentation = documentation;
		this.returnType = returnType;
	}
	
	public String getDocumentation() {
		return documentation;
	}

	public String getReturnType() {
		return returnType;
	}

	public String getId() {
		return id;
	}

	public Class<? extends Expression> getExpressionType() {
		return expressionType;
	}

	public String getHtmlDescription() {
		return String.format(FunctionProposalCollector.FORMAT, display, returnType, documentation);
	}

	public String getCompletion() {
		return completion;
	}

	public String getDisplay() {
		return display;
	}

}