package net.shushi93.craftinginterpreters;


abstract class Expr {
    static class Binary extends Expr {
        final Expr left;
        final Expr right;
        final Token operator;

        Binary(Expr left, Expr right, Token operator) {
            this.left = left;
            this.right = right;
            this.operator = operator;
        }
    }

    static class Grouping extends Expr {
        final Expr expr;

        Grouping(Expr expr) {
            this.expr = expr;
        }
    }

    static class Literal extends Expr {
        final Object value;

        Literal(Object value) {
            this.value = value;
        }
    }

    static class Unary extends Expr {
        final Expr right;
        final Token operator;

        Unary(Expr right, Token operator) {
            this.right = right;
            this.operator = operator;
        }
    }
}
