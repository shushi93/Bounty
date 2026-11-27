package net.shushi93.craftinginterpreters;

/// Prints the AST in a parenthesized format for debugging purposes, to allow clearly identifying the order of execution
/// of code.
class ASTPrinter implements Expression.Visitor<String> {
    /**
     * Main function that prints the AST <br>
     * Uses the Visitor Pattern to traverse the AST, and selects the correct visit method for each type of expression.
     *
     * @param expression the expression to print.
     */
    String print(Expression expression) {
        return expression.accept(this);
    }

    @Override
    public String visitBinaryExpression(Expression.Binary expression) {
        return parenthesize(expression.operator.lexeme(), expression.left, expression.right);
    }

    @Override
    public String visitGroupingExpression(Expression.Grouping expression) {
        return parenthesize("group", expression.expression);
    }

    /// returns "nil" if the literal is null, else the literal itself
    @Override
    public String visitLiteralExpression(Expression.Literal expression) {
        if (expression.value == null) return "nil";
        return expression.value.toString();
    }

    @Override
    public String visitUnaryExpression(Expression.Unary expression) {
        return parenthesize(expression.operator.lexeme(), expression.right);
    }

    /**
     * Parenthesizes the expression in a Lisp-like format <br>
     * Prints entire tree using recursion
     *
     * @param name        The lexeme or name of the expression
     * @param expressions varargs of expressions to print
     */
    private String parenthesize(String name, Expression... expressions) {
        StringBuilder b = new StringBuilder();

        b.append("(").append(name);
        for (Expression e : expressions) {
            b.append(" ");
            b.append(e.accept(this));
        }
        b.append(")");

        return b.toString();
    }

    //TODO maintain AST Printer
}
