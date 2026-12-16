package net.shushi93.craftinginterpreters;

import java.util.List;

abstract class Expression {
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
    Assign(Token name, Expression value) {
      this.name = name;
      this.value = value;
    }

    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitAssignExpression(this);
    }
    final Token name;
    final Expression value;
  }
  static class Binary extends Expression {
    Binary(Expression left, Expression right, Token operator) {
      this.left = left;
      this.right = right;
      this.operator = operator;
    }

    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitBinaryExpression(this);
    }
    final Expression left;
    final Expression right;
    final Token operator;
  }
  static class Call extends Expression {
    Call(Expression callee, Token paren, List<Expression> arguments) {
      this.callee = callee;
      this.paren = paren;
      this.arguments = arguments;
    }

    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitCallExpression(this);
    }
    final Expression callee;
    final Token paren;
    final List<Expression> arguments;
  }
  static class Grouping extends Expression {
    Grouping(Expression expression) {
      this.expression = expression;
    }

    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitGroupingExpression(this);
    }
    final Expression expression;
  }
  static class Literal extends Expression {
    Literal(Object value) {
      this.value = value;
    }

    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitLiteralExpression(this);
    }
    final Object value;
  }
  static class Unary extends Expression {
    Unary(Expression right, Token operator) {
      this.right = right;
      this.operator = operator;
    }

    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitUnaryExpression(this);
    }
    final Expression right;
    final Token operator;
  }
  static class Variable extends Expression {
    Variable(Token name) {
      this.name = name;
    }

    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitVariableExpression(this);
    }
    final Token name;
  }
  static class Logical extends Expression {
    Logical(Expression left, Token operator, Expression right) {
      this.left = left;
      this.operator = operator;
      this.right = right;
    }

    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitLogicalExpression(this);
    }
    final Expression left;
    final Token operator;
    final Expression right;
  }
  static class Ternary extends Expression {
    Ternary(Expression condition, Expression thenBranch, Expression elseBranch) {
      this.condition = condition;
      this.thenBranch = thenBranch;
      this.elseBranch = elseBranch;
    }

    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitTernaryExpression(this);
    }
    final Expression condition;
    final Expression thenBranch;
    final Expression elseBranch;
  }

  abstract <R> R accept(Visitor<R> visitor);
}
