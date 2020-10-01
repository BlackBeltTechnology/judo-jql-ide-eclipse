package hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import hu.blackbelt.judo.jql.ide.eclipse.sirius.ui.contentassist.AbstractProposalProvider.Proposal;
import hu.blackbelt.judo.meta.expression.CollectionExpression;
import hu.blackbelt.judo.meta.expression.Expression;
import hu.blackbelt.judo.meta.expression.NumericExpression;
import hu.blackbelt.judo.meta.expression.ObjectExpression;
import hu.blackbelt.judo.meta.expression.OrderedCollectionExpression;
import hu.blackbelt.judo.meta.expression.StringExpression;
import hu.blackbelt.judo.meta.expression.builder.jql.ExpressionBuildingVariableResolver;
import hu.blackbelt.judo.meta.expression.builder.jql.JqlExpressionBuildingContext;
import hu.blackbelt.judo.meta.jql.jqldsl.FunctionCall;
import hu.blackbelt.judo.meta.jql.jqldsl.FunctionedExpression;

public class FunctionProposalCollector {

	private static Map<Class<? extends Expression>, List<ExpressionFunctionProposal>> map = new HashMap<>();

	private static final String FORMAT = "<b>%s</b> : %s</i><br><br>%s";

	private ExpressionBuildingVariableResolver variableResolver;

	public static enum ExpressionFunctionProposal implements FunctionProposal {
		LENGTH("length()", "length()", StringExpression.class, "Returns the length of the string in characters",
				"Numeric"),
		FIRST("first(|)", "first(<i>n</i>)", StringExpression.class,
				"Returns the first <i>n</i> characters of the original string, or the original string if its size is less than <i>n</i>.",
				"String"),
		LAST("last(|)", "last(<i>n</i>)", StringExpression.class,
				"Returns the first <i>n</i> characters of the original string, or the original string if its size is less than <i>n</i>.",
				"String"),
		POSITION("position(|)", "position(<i>substring</i>)", StringExpression.class,
				"Returns the position of the first occurrence of a substring in the original string, or 0 if the original string does not contain the substring. Position of the first character is 1.",
				"Numeric"),
		LOWERCASE("lowerCase()", "lowerCase()", StringExpression.class,
				"Returns the original string with all alphabetic characters in lowercase.", "String"),
		UPPERCASE("upperCase()", "upperCase()", StringExpression.class,
				"Returns the original string with all alphabetic characters in uppercase.", "String"),
		MATCHES("matches(|)", "matches(<i>pattern</i>)", StringExpression.class,
				"Returns <i>true</i> if the string matches a given pattern (according to SQL LIKE syntax), <b>false</b> otherwise.",
				"Boolean"),
		REPLACE("replace(|)", "replace(<i>substring</i>, <i>replacement</i>)", StringExpression.class,
				"Returns a string where all substrings of the original string are replaced with a string.", "String"),
		TRIM("trim()", "trim()", StringExpression.class,
				"Returns the original string with all leading and trailing whitespace characters removed.", "String"),

		ROUND("round()", "round()", NumericExpression.class,
				"Numeric operation that can used only on non-integer numbers and resulting the round integer value.",
				"Numeric"),
		
		CONTAINER("container(|)", "container(<i>type</i>)", ObjectExpression.class,
				"Evaluates to the container of the instance when it is part of a container, which type is <i>type</i>, otherwise <b>undefined</b>.",
				"Object"),
		KINDOF("kindof(|)", "kindof(<i>type</i>)", ObjectExpression.class,
				"Evaluates to <b>true</b> if the given instance is or a descendant of <i>type</i>.",
				"Boolean"),
		TYPEOF("typeof(|)", "typeof(<i>type</i>)", ObjectExpression.class,
				"Evaluates to <b>true</b> if the given instance is of <i>type</i>.",
				"Boolean"),
		ASTYPE("asType(|)", "asType(<i>type</i>)", ObjectExpression.class,
				"Evaluates to the operand if its type is the same as given, otherwise evaluates as <b>undefined</b>",
				"Object"),
		ISDEFINED("isDefined()", "isDefined()", ObjectExpression.class,
				"Evaluates to true if the object is not undefined",
				"Boolean"),
		ISUNDEFINED("isUndefined()", "isUndefined()", ObjectExpression.class,
				"Evaluates to true if the object is undefined",
				"Boolean"),
		
		ANY("any()", "any()", CollectionExpression.class,
				"Returns an unspecified element from a collection.",
				"Object"),

		HEAD("head(|)", "head(<i>variable</i> | <i>selector</i> [ASC|DESC])", CollectionExpression.class,
				"Returns the first element based on the given sorting.",
				"Object"),
		TAIL("tail(|)", "tail(<i>variable</i> | <i>selector</i> [ASC|DESC])", OrderedCollectionExpression.class,
				"Returns the last element based on the given sotring.",
				"Object"),
//		LIMIT("limit(|)", "limit(<i>count</i>, <i>offset</i>)", OrderedCollectionExpression.class,
//				"Returns <i>count</i> number of elements from the <i>offset</i>.",
//				"Collection"),
//		JOIN("join()", "join(<i>variable</i> | <i>selector</i>, <i>delimiter</i>)", CollectionExpression.class,
//				"Evaluates to a string, where the given selection is concatenated using delimiter e.g. <pre><b>self=>products!join(p | p.productName, ', ')</b></pre>.",
//				"String"),
		COUNT("count()", "count()", CollectionExpression.class,
				"Evaluates to the number of elements in the collection.",
				"Integer"),
		SORT("sort(|)", "sort(<i>variable</i> | <i>selector</i> [ASC|DESC])", CollectionExpression.class,
				"Evaluates to a sorted collection, e.g. <pre><b>self=>products!sort(p | p.unitPrice, p.productName DESC)</b></pre>.",
				"Collection"),
		ASCOLLECTION("asCollection(|)", "asCollection(<i>type</i>)", CollectionExpression.class,
				"Evaluates to a collection of the given type, assuming the collection elements instanceof of the given type.",
				"Collection"),
		FILTER("filter(|)", "filter(<i>variable</i> | <i>logical expression</i>)",  CollectionExpression.class,
				"Returns a collection filtered by the <i>logical expression</i> e.g. <pre><b>self.orderDetails!filter(od | od.price < 10)</b></pre>",
				"Collection"),
		MIN("min(|)", "min(<i>variable</i> | <i>selector</i>)", CollectionExpression.class,
				"Returns the smallest number by applying the selector on the collection elements",
				"Numeric"),
		MAX("max(|)", "max(<i>variable</i> | <i>selector</i>)", CollectionExpression.class,
				"Returns the largest number by applying the selector on the collection elements",
				"Numeric"),		
		AVG("avg(|)", "avg(<i>variable</i> | <i>selector</i>)", CollectionExpression.class,
				"Returns average of the numbers by applying the selector on the collection elements",
				"Numeric"),		
		SUM("sum(|)", "sum(<i>variable</i> | <i>selector</i>)", CollectionExpression.class,
				"Returns sum of the numbers by applying the selector on the collection elements",
				"Numeric"),
		EMPTY("empty()", "empty()", CollectionExpression.class,
				"Returns true if the collection is empty",
				"Boolean"),

		;
		
		public static List<ExpressionFunctionProposal> getLambdaEnabledProposals() {
			return Arrays.asList(/*JOIN,*/ SORT, FILTER, MIN, MAX, AVG, SUM, HEAD, TAIL);
		}

		private String completion;
		private String display;
		private String documentation;
		private String returnType;

		ExpressionFunctionProposal(String completion, String display, Class<? extends Expression> expressionType,
				String documentation, String returnType) {
			
			this.completion = completion;
			this.display = display;
			this.documentation = documentation;
			this.returnType = returnType;
			if (!map.containsKey(expressionType)) {
				map.put(expressionType, new ArrayList<>());
			}
			map.get(expressionType).add(this);
		}

		@Override
		public String getHtmlDescription() {
			return String.format(FORMAT, display, returnType, documentation);
		}

		@Override
		public String getCompletion() {
			return completion;
		}

		@Override
		public String getDisplay() {
			return display;
		}
	}
	
	public FunctionProposalCollector() {
		this.variableResolver = new JqlExpressionBuildingContext();
	}
	
	public FunctionProposalCollector(ExpressionBuildingVariableResolver variableResolver) {
		this.variableResolver = variableResolver; 
	}

	public static List<ExpressionFunctionProposal> getFunctionsForExpression(Expression expression) {
		return map.entrySet().stream().filter(entry -> entry.getKey().isInstance(expression))
				.flatMap(entry -> entry.getValue().stream()).collect(Collectors.toList());
	}

	public List<Proposal> getProposals(ExpressionProposalProviderContext context, FunctionCall functionCall) {
		List<Proposal> proposals = new ArrayList<>();
		context.addLambdaVariablesToScope(functionCall, variableResolver);
		FunctionedExpression copy = AbstractProposalProviderContext.deleteFromParentCopy(FunctionedExpression.class, functionCall);
		Expression operandExpression = context.createExpression(copy, variableResolver);
		for (ExpressionFunctionProposal function : getFunctionsForExpression(operandExpression)) {
			proposals.add(new Proposal.Builder().withText(function.getCompletion())
					.withDisplayText(function.getDisplay()).withAdditionalInfo(function.getHtmlDescription()).build());
		}
		context.popLambdaVariablesFromScope(variableResolver);
		return proposals;
	}

}
