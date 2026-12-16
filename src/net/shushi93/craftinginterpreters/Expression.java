package net.shushi93.craftinginterpreters;

import java.util.List;

abstract class Expression {
    abstract <R> R accept(Visitor<R> visitor);

    interface Visitor<R> {
        R visitAssignExpression(Assign expression);

        R visitBinaryExpression(Binary expression);

        R visitCallExpression(Call expression);

        R visitGroupingExpression(Grouping expression);

        R visitLiteralExpression(Literal expression);

        R visitUnaryExpression(Unary expression);

        R visitVariableExpression(Variable expression);

        R visitLogicalExpression(Logical expression);

        R visitTernaryExpression(Ternary expression);
    }

    static class Assign extends Expression {
        final Token name;
        final Expression value;

        Assign(Token name, Expression value) {
            this.name = name;
            this.value = value;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitAssignExpression(this);
        }
    }

    static class Binary extends Expression {
        final Expression left;
        final Expression right;
        final Token operator;

        Binary(Expression left, Expression right, Token operator) {
            this.left = left;
            this.right = right;
            this.operator = operator;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitBinaryExpression(this);
        }
    }

    static class Call extends Expression {
        final Expression callee;
        final Token paren;
        final List<Expression> arguments;

        Call(Expression callee, Token paren, List<Expression> arguments) {
            this.callee = callee;
            this.paren = paren;
            this.arguments = arguments;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitCallExpression(this);
        }
    }

    static class Grouping extends Expression {
        final Expression expression;

        Grouping(Expression expression) {
            this.expression = expression;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitGroupingExpression(this);
        }
    }

    static class Literal extends Expression {
        final Object value;

        Literal(Object value) {
            this.value = value;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitLiteralExpression(this);
        }
    }

    static class Unary extends Expression {
        final Expression right;
        final Token operator;

        Unary(Expression right, Token operator) {
            this.right = right;
            this.operator = operator;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitUnaryExpression(this);
        }
    }

    static class Variable extends Expression {
        final Token name;

        Variable(Token name) {
            this.name = name;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitVariableExpression(this);
        }
    }

    static class Logical extends Expression {
        final Expression left;
        final Token operator;
        final Expression right;

        Logical(Expression left, Token operator, Expression right) {
            this.left = left;
            this.operator = operator;
            this.right = right;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitLogicalExpression(this);
        }
    }

    static class Ternary extends Expression {
        final Expression condition;
        final Expression thenBranch;
        final Expression elseBranch;

        Ternary(Expression condition, Expression thenBranch, Expression elseBranch) {
            this.condition = condition;
            this.thenBranch = thenBranch;
            this.elseBranch = elseBranch;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitTernaryExpression(this);
        }
    }
}
