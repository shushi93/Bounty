package net.shushi93.craftinginterpreters;

import net.shushi93.craftinginterpreters.exceptions.Break;
import net.shushi93.craftinginterpreters.exceptions.Continue;
import net.shushi93.craftinginterpreters.exceptions.Return;
import net.shushi93.craftinginterpreters.exceptions.RuntimeError;
import org.jetbrains.annotations.Nullable;

import java.util.List;

class Interpreter implements Expression.Visitor<Object>, Statement.Visitor<Void> {
    final Environment globals = new Environment();
    private Environment environment = globals;

    Interpreter() {
        globals.define("clock", new LoxCallable() {
            @Override
            public int arity() {
                return 0;
            }

            @Override
            public Object call(Interpreter interpreter, List<Object> arguments) {
                return (double) System.currentTimeMillis() / 1000.0;
            }

            @Override
            public String toString() {
                return "<native fn>";
            }
        });
    }

    /// Interprets a list of statements by {@link #execute(Statement)}-ing them and catching any {@link RuntimeError}s
    /// thrown during execution.
    void interpret(List<Statement> statements) {
        try {
            for (Statement statement : statements) {
                execute(statement);
            }
        } catch (RuntimeError ex) {
            Lox.runtimeError(ex);
        }
    }

    /// Interprets the expression and prints the result to the console
    void interpret(Expression e) {
        try {
            Object value = evaluate(e);
            System.out.println(stringify(value));
        } catch (RuntimeError ex) {
            Lox.runtimeError(ex);
        }
    }

    /// Uses Visitor Pattern to select the correct visit method for the given statement and execute it.
    private void execute(Statement s) {
        s.accept(this);
    }

    /// Converts the runtime value into a string representation
    private String stringify(Object o) {
        if (o == null) return "nil";

        if (o instanceof Double) {
            String text = o.toString();
            if (text.endsWith(".0")) {
                text = text.substring(0, text.length() - 2);
            }
            return text;
        }

        return o.toString();
    }

    @Override
    public Object visitAssignExpression(Expression.Assign expression) {
        Object value = evaluate(expression.value);
        environment.assign(expression.name, value);
        return value;
    }

    /**
     * Evaluates and returns the result of a binary expression.
     * {@code +}, {@code -} & {@code ×} allow mixed type operations.
     *
     * <p>
     * '+':
     * <blockquote>
     * string + string = string concatenation <br>
     * string + number = string concatenation <br>
     * number + number = addition <br>
     * </blockquote>
     *
     * <p>
     * '-':
     * <blockquote>
     * string - string = removes first occurrence of substring from string. The string to be removed from is the left
     * operand. <br>
     * string - number = number, where the string is converted to the sum of its characters' ASCII values <br>
     * number - number = subtraction <br>
     * </blockquote>
     *
     * <p>
     * '*':
     * <blockquote>
     * string * number = string repetition <br>
     * number * number = multiplication
     * </blockquote>
     */
    @Override
    public Object visitBinaryExpression(Expression.Binary expression) {
        Object left = evaluate(expression.left);
        Object right = evaluate(expression.right);

        return switch (expression.operator.type()) {
            case MINUS -> {
                if (left instanceof Double && right instanceof Double) yield (double) left - (double) right;

                if (left instanceof String && right instanceof Double) {
                    int sum = 0;
                    for (char c : ((String) left).toCharArray()) sum += c;
                    yield sum - (double) right;
                }

                if (left instanceof Double && right instanceof String) {
                    int sum = 0;
                    for (char c : ((String) right).toCharArray()) sum += c;
                    yield sum - (double) left;
                }

                if (left instanceof String && right instanceof String)
                    yield ((String) left).replaceFirst((String) right, "");

                throw new RuntimeError("Operands must be two numbers, two strings or a number & string", expression.operator);
            }
            case SLASH -> {
                checkNumberOperands(expression.operator, left, right);
                var result = (double) left / (double) right;
                if (result == Double.POSITIVE_INFINITY)
                    throw new RuntimeError("Zero Division Error", expression.operator);
                yield result;
            }
            case STAR -> {
                if (left instanceof Double && right instanceof Double) yield (double) left * (double) right;

                if (left instanceof Double && right instanceof String) yield ((String) right).repeat((int) left);

                if (left instanceof String && right instanceof Double)
                    yield ((String) left).repeat(((Double) right).intValue());

                throw new RuntimeError("Operands must be two numbers or a number & string", expression.operator);
            }
            case PLUS -> {
                if (left instanceof Double && right instanceof Double) yield (double) left + (double) right;

                if (left instanceof String && right instanceof String) yield left + (String) right;

                if (left instanceof String && right instanceof Double) yield left + stringify(right);

                if (left instanceof Double && right instanceof String) yield stringify(left) + right;

                throw new RuntimeError("Operands must be two numbers, two strings or a number & string", expression.operator);
            }
            case GREATER -> {
                checkNumberOperands(expression.operator, left, right);
                yield (double) left > (double) right;
            }
            case GREATER_EQUAL -> {
                checkNumberOperands(expression.operator, left, right);
                yield (double) left >= (double) right;
            }
            case LESS -> {
                checkNumberOperands(expression.operator, left, right);
                yield (double) left < (double) right;
            }
            case LESS_EQUAL -> {
                checkNumberOperands(expression.operator, left, right);
                yield (double) left <= (double) right;
            }
            case BANG_EQUAL -> !isEqual(left, right);
            case EQUAL_EQUAL -> isEqual(left, right);
            default -> null;
        };
    }

    @Override
    public Object visitCallExpression(Expression.Call expression) {
        Object callee = evaluate(expression.callee);

        List<Object> arguments = expression.arguments.stream().map(this::evaluate).toList();

        if (!(callee instanceof LoxCallable function))
            throw new RuntimeError("Can only call functions and classes.", expression.paren);

        if (arguments.size() != function.arity())
            throw new RuntimeError("Expected " + function.arity() + " arguments but got " + arguments.size() + ".", expression.paren);

        return function.call(this, arguments);
    }

    @Override
    public Object visitGroupingExpression(Expression.Grouping expression) {
        return evaluate(expression.expression);
    }

    /// Converts literal tree node into runtime value
    @Override
    public Object visitLiteralExpression(Expression.Literal expression) {
        return expression.value;
    }

    /// Evaluates unary expressions, such as negation and logical NOT
    @Override
    public Object visitUnaryExpression(Expression.Unary expression) {
        Object right = evaluate(expression.right);

        return switch (expression.operator.type()) {
            case MINUS -> {
                checkNumberOperand(expression.operator, right);
                yield -(double) right;
            }
            case BANG -> !isTruthy(right);
            default -> null;
        };

    }

    /// Gets the value of a variable from memory
    @Override
    public Object visitVariableExpression(Expression.Variable expression) {
        return environment.get(expression.name);
    }

    @Override
    public Object visitLogicalExpression(Expression.Logical expression) {
        Object left = evaluate(expression.left);

        if (expression.operator.type() == TokenType.OR) if (isTruthy(left)) return left; //short circuit on OR true
        else if (!isTruthy(left)) return left;

        return evaluate(expression.right);
    }

    @Override
    public Object visitTernaryExpression(Expression.Ternary expression) {
        if (isTruthy(evaluate(expression.condition))) return evaluate(expression.thenBranch);
        else return evaluate(expression.elseBranch);
    }

    /**
     * Checks if a unary operand is of type {@link Double}
     *
     * @param operand  the unary operand, which is a number of type {@link Double}
     * @param operator the unary operator, which is either {@code -} or {@code !}
     * @throws RuntimeError if the operand is not of type {@link Double}
     */
    private void checkNumberOperand(Token operator, Object operand) {
        if (operand instanceof Double) return;
        throw new RuntimeError("Operand must be a number.", operator);
    }

    /**
     * Checks if both binary operands are of type {@link Double}
     *
     * @throws RuntimeError if either operand is not of type {@link Double}
     */
    private void checkNumberOperands(Token operator, Object left, Object right) {
        if (left instanceof Double && right instanceof Double) return;
        throw new RuntimeError("Operands must be numbers.", operator);
    }

    /**
     * @param object The object to check for truthiness
     * @return true for all values except {@code null} and {@code false}
     */
    private boolean isTruthy(Object object) {
        if (object == null) return false;
        if (object instanceof Boolean) return (boolean) object;
        return true;
    }

    /**
     * 0 is false, 1 is true <br>
     * null is false <br>
     * An empty array or string is false <br>
     * Everything else is true
     *
     * @param object The object to check for truthiness
     */
    @SuppressWarnings("unused")
    private boolean isTruthyPlus(Object object) {
        return switch (object) {
            case null -> false;
            case Boolean _ -> (boolean) object;
            case Double _ -> (double) object != 0;
            case String s -> !s.isEmpty();
            case Object[] objects -> objects.length != 0;
            default -> true;
        };

    }

    /**
     * If both objects are null, they are equal.
     * If one is null, they are not equal.
     * Else, they are equal if their values are equal.
     *
     * @return Equality of two {@code @Nullable} objects
     */
    private Boolean isEqual(@Nullable Object a, @Nullable Object b) {
        if (a == null && b == null) return true;
        if (a == null) return false;

        return a.equals(b);
    }

    private Object evaluate(Expression e) {
        return e.accept(this);
    }

    @Override
    public Void visitExprStatement(Statement.Expr statement) {
        evaluate(statement.expression);
        return null;
    }

    @Override
    public Void visitPrintStatement(Statement.Print statement) {
        Object value = evaluate(statement.expression);
        System.out.println(stringify(value));
        return null;
    }

    @Override
    public Void visitReturnStatement(Statement.Return statement) {
        Object value = null;
        if (statement.value != null) value = evaluate(statement.value);
        throw new Return(value);
    }

    @Override
    public Void visitVarStatement(Statement.Var statement) {
        Object value = Environment.NULL.class;
        if (statement.initializer != null) {
            value = evaluate(statement.initializer);
        }

        environment.define(statement.name.lexeme(), value);
        return null;
    }

    @Override
    public Void visitBlockStatement(Statement.Block statement) {
        executeBlock(statement.statements, new Environment(environment));
        return null;
    }

    @Override
    public Void visitFunctionStatement(Statement.Function statement) {
        LoxFunction f = new LoxFunction(statement, environment);
        environment.define(statement.name.lexeme(), f);
        return null;
    }

    @Override
    public Void visitIfStatement(Statement.If statement) {
        if (isTruthy(evaluate(statement.condition))) execute(statement.thenBranch);
        else if (statement.elseBranch != null) execute(statement.elseBranch);

        return null;
    }

    @Override
    public Void visitWhileStatement(Statement.While statement) {
        try {
            while (isTruthy(evaluate(statement.condition))) {
                try {
                    execute(statement.body);
                } catch (Continue _) {}
            }
        } catch (Break _) {}
        return null;
    }

    @Override
    public Void visitBreakStatement(Statement.Break statement) {
        throw new Break();
    }

    @Override
    public Void visitContinueStatement(Statement.Continue statement) {
        throw new Continue();
    }

    void executeBlock(List<Statement> statements, Environment environment) {
        Environment previous = this.environment;

        try {
            this.environment = environment;

            for (Statement s : statements) {
                execute(s);
            }
        } finally {
            this.environment = previous;
        }
    }
}
