package net.shushi93.craftinginterpreters;

import java.util.List;

/// Prints the AST in a parenthesized format for debugging purposes, to allow clearly identifying the order of execution
/// of code.
class ASTPrinter implements Expression.Visitor<String>, Statement.Visitor<String> {
    boolean b = false;


    /**
     * Main function that prints the AST <br>
     * Uses the Visitor Pattern to traverse the AST, and selects the correct visit method for each type of expression.
     *
     * @param expression the expression to print.
     */
    @Deprecated
    String print(Expression expression, boolean rpn) {
        this.b = rpn;
        return expression.accept(this);
    }

    @Deprecated
    String print(Expression expression) {
        return expression.accept(this);
    }

    String print(List<Statement> statements) {
        StringBuilder str = new StringBuilder();

        for (Statement s : statements) {
            str.append(s.accept(this)).append("\n");
        }

        return str.toString();

    }

    @Override
    public String visitAssignExpression(Expression.Assign expression) {
        return "";
    }

    @Override
    public String visitBinaryExpression(Expression.Binary expression) {
        return parenthesize(expression.operator.lexeme(), expression.left, expression.right);
    }

    @Override
    public String visitCallExpression(Expression.Call expression) {
        return "";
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

    @Override
    public String visitVariableExpression(Expression.Variable expression) {
        return "";
    }

    @Override
    public String visitLogicalExpression(Expression.Logical expression) {
        return "";
    }

    @Override
    public String visitTernaryExpression(Expression.Ternary expression) {
        return "";
    }

    /**
     * Parenthesizes the expression in a Lisp-like format <br>
     * Prints entire tree using recursion
     *
     * @param name        The lexeme or name of the expression
     * @param expressions varargs of expressions to print
     */
    private String parenthesize(String name, Expression... expressions) {
        if (b) return rpn(name, expressions);

        StringBuilder b = new StringBuilder();

        b.append("(").append(name);
        for (Expression e : expressions) {
            b.append(" ");
            b.append(e.accept(this));
        }
        b.append(")");

        return b.toString();
    }

    @Override
    public String visitExprStatement(Statement.Expr statement) {
        return null;
    }

    @Override
    public String visitPrintStatement(Statement.Print statement) {
        return null;
    }

    @Override
    public String visitReturnStatement(Statement.Return statement) {
        return "";
    }

    @Override
    public String visitVarStatement(Statement.Var statement) {
        return "";
    }

    @Override
    public String visitBlockStatement(Statement.Block statement) {
        return "";
    }

    @Override
    public String visitFunctionStatement(Statement.Function statement) {
        return "";
    }

    @Override
    public String visitIfStatement(Statement.If statement) {
        return "";
    }

    @Override
    public String visitWhileStatement(Statement.While statement) {
        return "";
    }

    @Override
    public String visitBreakStatement(Statement.Break statement) {
        return "";
    }

    @Override
    public String visitContinueStatement(Statement.Continue statement) {
        return "";
    }

    private String rpn(String name, Expression... expressions) {
        StringBuilder b = new StringBuilder();
        if (name.equals("group")) return expressions[0].accept(this);

        for (Expression e : expressions) {
            b.append(e.accept(this)).append(' ');
        }
        b.append(name);
        return b.toString();
    }

    //TODO maintain AST Printer
}
