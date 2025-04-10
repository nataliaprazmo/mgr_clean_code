package tomasz.test.interpreter.query;

import org.springframework.stereotype.Component;
import tomasz.test.interpreter.expressions.Expression;
import tomasz.test.interpreter.expressions.nonterminal.AndExpression;
import tomasz.test.interpreter.expressions.nonterminal.NotExpression;
import tomasz.test.interpreter.expressions.nonterminal.OrExpression;
import tomasz.test.interpreter.expressions.terminal.*;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

// start L4 interpreter parser
@Component
public class QueryParser {
    private static final Pattern TERM_PATTERN = Pattern.compile("(\\w+):(?:([\\w&\\s-]+)|'([^']*)'|\"([^\"]*)\")");

//    public Expression parse(String query) {
//        query = query.trim();
//
//        if (query.isEmpty()) {
//            throw new IllegalArgumentException("Query cannot be empty");
//        }
//
//        // Split based on AND operator first
//        if (query.contains(" AND ")) {
//            String[] parts = query.split(" AND ", 2);
//            return new AndExpression(parse(parts[0]), parse(parts[1]));
//        }
//
//        // Then split based on OR operator
//        if (query.contains(" OR ")) {
//            String[] parts = query.split(" OR ", 2);
//            return new OrExpression(parse(parts[0]), parse(parts[1]));
//        }
//
//        // Handle NOT operator
//        if (query.startsWith("NOT ")) {
//            String remainder = query.substring(4);
//            return new NotExpression(parse(remainder));
//        }
//
//        // Handle terminal expressions
//        Matcher matcher = TERM_PATTERN.matcher(query);
//        if (matcher.matches()) {
//            String field = matcher.group(1).toLowerCase();
//            String value = matcher.group(2); // Unquoted
//            if (value == null) value = matcher.group(3); // Single-quoted
//            if (value == null) value = matcher.group(4);
//
//            return switch (field) {
//                case "title" -> new TitleExpression(value);
//                case "content" -> new ContentExpression(value);
//                case "category" -> new CategoryExpression(value);
//                case "tag" -> new TagExpression(value);
//                case "author" -> new AuthorExpression(value);
//                default -> throw new IllegalArgumentException("Unknown search field: " + field);
//            };
//        }
//
//        throw new IllegalArgumentException("Invalid query syntax: " + query);
//    }

    // T9 skrócenie metody
    // wydzielenie różnych funkcjonalności do funkcji
    public Expression parse(String query) {
        String trimmedQuery = query.trim();

        validateQuery(trimmedQuery);

        // Przetwarzanie złożonych wyrażeń
        if (containsAndOperator(trimmedQuery)) {
            return createAndExpression(trimmedQuery);
        }

        if (containsOrOperator(trimmedQuery)) {
            return createOrExpression(trimmedQuery);
        }

        if (startsWithNotOperator(trimmedQuery)) {
            return createNotExpression(trimmedQuery);
        }

        // Przetwarzanie wyrażeń terminalnych
        return createTerminalExpression(trimmedQuery);
    }

    // T9 jedna rola funkcji
    private void validateQuery(String query) {
        if (query.isEmpty()) {
            throw new IllegalArgumentException("Query cannot be empty");
        }
    }

    // T9 jedna rola funkcji
    private boolean containsAndOperator(String query) {
        return query.contains(" AND ");
    }

    // T9 jedna rola funkcji
    private Expression createAndExpression(String query) {
        String[] parts = query.split(" AND ", 2);
        return new AndExpression(parse(parts[0]), parse(parts[1]));
    }

    // T9 jedna rola funkcji
    private boolean containsOrOperator(String query) {
        return query.contains(" OR ");
    }

    // T9 jedna rola funkcji
    private Expression createOrExpression(String query) {
        String[] parts = query.split(" OR ", 2);
        return new OrExpression(parse(parts[0]), parse(parts[1]));
    }

    // T9 jedna rola funkcji
    private boolean startsWithNotOperator(String query) {
        return query.startsWith("NOT ");
    }

    // T9 jedna rola funkcji
    private Expression createNotExpression(String query) {
        String remainder = query.substring(4);
        return new NotExpression(parse(remainder));
    }

    // T9 jedna rola funkcji
    private Expression createTerminalExpression(String query) {
        Matcher matcher = TERM_PATTERN.matcher(query);
        if (matcher.matches()) {
            String field = matcher.group(1).toLowerCase();
            String value = extractValueFromMatcher(matcher);

            return createExpressionByField(field, value);
        }

        throw new IllegalArgumentException("Invalid query syntax: " + query);
    }

    // T9 jedna rola funkcji
    private String extractValueFromMatcher(Matcher matcher) {
        String value = matcher.group(2); // Unquoted
        if (value == null) value = matcher.group(3); // Single-quoted
        if (value == null) value = matcher.group(4); // Double-quoted
        return value;
    }

    // T9 jedna rola funkcji
    private Expression createExpressionByField(String field, String value) {
        return switch (field) {
            case "title" -> new TitleExpression(value);
            case "content" -> new ContentExpression(value);
            case "category" -> new CategoryExpression(value);
            case "tag" -> new TagExpression(value);
            case "author" -> new AuthorExpression(value);
            default -> throw new IllegalArgumentException("Unknown search field: " + field);
        };
    }
}