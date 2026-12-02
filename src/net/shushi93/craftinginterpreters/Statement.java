package net.shushi93.craftinginterpreters;

abstract class Statement {
    abstract <R> R accept(Visitor<R> visitor);

    interface Visitor<R> {
        R visitExprStatement(Expr statement);

        R visitPrintStatement(Print statement);

        R visitVarStatement(Var statement);
    }

    static class Expr extends Statement {
        final Expression expression;

        Expr(Expression expression) {
            this.expression = expression;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitExprStatement(this);
        }
    }

    static class Print extends Statement {
        final Expression expression;

        Print(Expression expression) {
            this.expression = expression;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitPrintStatement(this);
        }
    }

    static class Var extends Statement {
        final Token name;
        final Expression initializer;

        Var(Token name, Expression initializer) {
            this.name = name;
            this.initializer = initializer;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitVarStatement(this);
        }
    }
}
