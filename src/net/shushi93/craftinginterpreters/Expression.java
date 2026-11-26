package net.shushi93.craftinginterpreters;

/**
 * AST of the language
 */
interface Expression {
    record Binary(Expression left, Expression right, Token operator) implements Expression {}

    record Grouping(Expression expression) implements Expression {}

    record Literal(Object value) implements Expression {}

    record Unary(Expression right, Token operator) implements Expression {}
}
