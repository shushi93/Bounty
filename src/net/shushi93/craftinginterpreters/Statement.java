package net.shushi93.craftinginterpreters;

import java.util.List;

abstract class Statement {
    abstract <R> R accept(Visitor<R> visitor);

    interface Visitor<R> {
        R visitExprStatement(Expr statement);

        R visitPrintStatement(Print statement);

        R visitReturnStatement(Return statement);

        R visitVarStatement(Var statement);

        R visitBlockStatement(Block statement);

        R visitFunctionStatement(Function statement);

        R visitIfStatement(If statement);

        R visitWhileStatement(While statement);

        R visitBreakStatement(Break statement);

        R visitContinueStatement(Continue statement);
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

    static class Return extends Statement {
        final Token keyword;
        final Expression value;

        Return(Token keyword, Expression value) {
            this.keyword = keyword;
            this.value = value;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitReturnStatement(this);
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

    static class Block extends Statement {
        final List<Statement> statements;

        Block(List<Statement> statements) {
            this.statements = statements;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitBlockStatement(this);
        }
    }

    static class Function extends Statement {
        final Token name;
        final List<Token> params;
        final List<Statement> body;

        Function(Token name, List<Token> params, List<Statement> body) {
            this.name = name;
            this.params = params;
            this.body = body;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitFunctionStatement(this);
        }
    }

    static class If extends Statement {
        final Expression condition;
        final Statement thenBranch;
        final Statement elseBranch;

        If(Expression condition, Statement thenBranch, Statement elseBranch) {
            this.condition = condition;
            this.thenBranch = thenBranch;
            this.elseBranch = elseBranch;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitIfStatement(this);
        }
    }

    static class While extends Statement {
        final Expression condition;
        final Statement body;
        final Expression inc;

        While(Expression condition, Statement body, Expression inc) {
            this.condition = condition;
            this.body = body;
            this.inc = inc;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitWhileStatement(this);
        }
    }

    static class Break extends Statement {
        final Token keyword;

        Break(Token keyword) {
            this.keyword = keyword;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitBreakStatement(this);
        }
    }

    static class Continue extends Statement {
        final Token keyword;

        Continue(Token keyword) {
            this.keyword = keyword;
        }

        @Override
        <R> R accept(Visitor<R> visitor) {
            return visitor.visitContinueStatement(this);
        }
    }
}
