package hu.blackbelt.judo.jql.ide.eclipse.sirius.internal;

import java.util.Arrays;

public enum ExpressionFieldType {

	GETTER("getterExpression"), SETTER("setterExpression"), FILTER("filterExpression"),
	DEFAULT("defaultExpression"),
	RANGE("rangeExpression", null, null, -1), ISACTIVE("isActiveExpression", "Boolean", null, null);

	private final String id;
	private final String type;
	private final Integer lower;
	private final Integer upper;

	ExpressionFieldType(String id) {
		this(id, null, null, null);
	}

	ExpressionFieldType(String id, String type, Integer lower, Integer upper) {
		this.id = id;
		this.type = type;
		this.lower = lower;
		this.upper = upper;
	}

	public String getId() {
		return id;
	}

	public String getType() {
		return type;
	}

	public Integer getLower() {
		return lower;
	}

	public Integer getUpper() {
		return upper;
	}

	public static ExpressionFieldType getById(String id) {
		return Arrays.stream(values()).filter(t -> id.toLowerCase().endsWith(t.id.toLowerCase())).findAny().orElse(null);
	}

}
