package net.shushi93.craftinginterpreters;

import net.shushi93.craftinginterpreters.exceptions.RuntimeError;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static net.shushi93.craftinginterpreters.TokenType.*;

/**
 * Grammar used:
 * <blockquote>
 * expression     → equality ; <br>
 * equality       → comparison ( ( "!=" | "==" ) comparison )* ; <br>
 * comparison     → term ( ( ">" | ">=" | "<" | "<=" ) term )* ; <br>
 * term           → factor ( ( "-" | "+" ) factor )* ; <br>
 * factor         → unary ( ( "/" | "*" ) unary )* ; <br>
 * unary          → ( "!" | "-" ) unary | primary ; <br>
 * primary        → NUMBER | STRING | "true" | "false" | "nil" | "(" expression ")" ; <br>
 * </blockquote>
 */
class Parser {
    private final List<Token> tokens;
    boolean repl = false;
    /// Index of the **next** token to be parsed.
    private int current = 0;

    Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    /// starts the parser
    List<Statement> parse() {
        List<Statement> statements = new ArrayList<>();
        while (!isAtEnd()) {
            statements.add(declaration());
        }

        return statements;
    }

    Expression parseExpression() {
        repl = true;
        try {
            return expression();
        } catch (ParseError e) {
            return null;
        }
    }

    private Statement declaration() {
        try {
            if (match(VAR)) return varDeclaration();
            if (match(FUN)) return function("function");

            return statement();
        } catch (ParseError e) {
            synchronize();
            return null;
        }
    }

    private Statement.Function function(String kind) {
        Token name = consume(IDENTIFIER, "Expect " + kind + " name.");
        consume(LEFT_PAREN, "Expect '(' after " + kind + " name.");
        List<Token> params = new ArrayList<>();
        if (!check(RIGHT_PAREN)) {
            do {
                if (params.size() >= 255) {
                    //noinspection ThrowableNotThrown
                    error(peek(), "Can't have more than 255 parameters.");
                }
                params.add(consume(IDENTIFIER, "Expect parameter name."));
            } while (match(COMMA));
        }
        consume(RIGHT_PAREN, "Expect ')' after parameters.");
        consume(LEFT_BRACE, "Expect '{' before " + kind + " body.");
        List<Statement> body = block();
        return new Statement.Function(name, params, body);
    }

    private Statement varDeclaration() {
        Token name = consume(IDENTIFIER, "Expect variable name.");

        Expression init = null;
        if (match(EQUAL)) {
            init = expression();
        }

        consume(SEMICOLON, "Expect ';' after variable declaration.");
        return new Statement.Var(name, init);
    }

    /// Passes logic to correct function to handle statement
    private Statement statement() {
        if (match(FOR)) return forStatement();
        if (match(IF)) return ifStatement();
        if (match(PRINT)) return printStatement();
        if (match(RETURN)) return returnStatement();
        if (match(WHILE)) return whileStatement();
        if (match(BREAK)) return breakStatement();
        if (match(CONTINUE)) return continueStatement();
        if (match(LEFT_BRACE)) return new Statement.Block(block());

        return expressionStatement();
    }

    private Statement continueStatement() {
        Token keyword = previous();
        consume(SEMICOLON, "Expect ';' after continue.");

        return new Statement.Continue(keyword);
    }

    private Statement breakStatement() {
        Token keyword = previous();
        consume(SEMICOLON, "Expect ';' after break.");

        return new Statement.Break(keyword);
    }

    private Statement returnStatement() {
        Token keyword = previous();
        Expression value = null;

        if (!check(SEMICOLON)) value = expression();

        consume(SEMICOLON, "Expect ';' after return value.");

        return new Statement.Return(keyword, value);
    }

    /// Desugars for into while loop.
    private Statement forStatement() {
        consume(LEFT_PAREN, "Expect '(' after 'for'.");

        Statement init;
        if (match(SEMICOLON)) init = null;
        else if (match(VAR)) init = varDeclaration();
        else init = expressionStatement();

        Expression condition = null;
        if (!check(SEMICOLON)) condition = expression();
        consume(SEMICOLON, "Expect ';' after loop condition.");

        Expression inc = null;
        if (!check(RIGHT_PAREN)) inc = expression();
        consume(RIGHT_PAREN, "Expect ')' after for clauses.");

        Statement body = statement();

        if (inc != null) {
            body = new Statement.Block(
                    Arrays.asList(
                            body,
                            new Statement.Expr(inc)
                    )
            );
        }

        if (condition == null) condition = new Expression.Literal(true);
        body = new Statement.While(condition, body, inc);

        if (init != null) body = new Statement.Block(Arrays.asList(init, body));

        return body;

    }

    private Statement whileStatement() {
        consume(LEFT_PAREN, "Expect '(' after 'while'.");
        Expression condition = expression();
        consume(RIGHT_PAREN, "Expect ')' after condition.");
        Statement body = statement();

        return new Statement.While(condition, body, null);
    }

    private Statement ifStatement() {
        consume(LEFT_PAREN, "Expect '(' after 'if'.");
        Expression condition = expression();
        consume(RIGHT_PAREN, "Expect ')' after if condition.");

        Statement thenBranch = statement();
        Statement elseBranch = null;
        if (match(ELSE)) elseBranch = statement();

        return new Statement.If(condition, thenBranch, elseBranch);
    }


    /// A block is a separate {@link Environment} with its own scope. It is usually enclosed in braces.
    private List<Statement> block() {
        List<Statement> statements = new ArrayList<>();

        while (!check(RIGHT_BRACE) && !isAtEnd()) {
            statements.add(declaration());
        }

        consume(RIGHT_BRACE, "Expect '}' after block.");
        return statements;
    }

    private Statement expressionStatement() {
        Expression e = expression();
        consume(SEMICOLON, "Expect ';' after expression.");
        return new Statement.Expr(e);
    }

    private Statement printStatement() {
        Expression value = expression();
        consume(SEMICOLON, "Expect ';' after value.");
        return new Statement.Print(value);
    }

    /// First rule in grammar, expands only to equality
    private Expression expression() {
        return assignment();
    }

    /**
     * Parses an assignment expression.
     * {@link #error(Token, String)} is not thrown as the {@link Parser} does not need to enter panic mode for
     * assignment expressions.
     *
     * @return The parsed assignment expression.
     */
    private Expression assignment() {
        Expression e = ternary();

        if (match(EQUAL)) {
            Token equals = previous();
            Expression value = assignment();

            if (e instanceof Expression.Variable) {
                Token name = ((Expression.Variable) e).name;
                return new Expression.Assign(name, value);
            }

            //noinspection ThrowableNotThrown
            error(equals, "Invalid assignment target.");
        }

        return e;
    }

    private Expression ternary() {
        Expression e = or();

        if (match(QUESTION_MARK)) {
            Expression thenBranch = expression();
            consume(COLON, "Expect ':' after then branch of ternary expression.");
            Expression elseBranch = ternary();
            return new Expression.Ternary(e, thenBranch, elseBranch);
        }
        return e;
    }

    private Expression or() {
        Expression e = and();

        while (match(OR)) {
            Token operator = previous();
            Expression right = and();
            e = new Expression.Logical(e, operator, right);
        }
        return e;
    }

    private Expression and() {
        Expression e = equality();

        while (match(AND)) {
            Token operator = previous();
            Expression right = equality();
            e = new Expression.Logical(e, operator, right);
        }
        return e;
    }

    // TODO Add support for comma expressions (Challenge 6.1 & 6.2)

    private Expression equality() {
        Expression e = comparison(); // matches first comparison non-terminal

        while (match(BANG_EQUAL, EQUAL_EQUAL)) {
            Token operator = previous();
            Expression right = comparison();
            e = new Expression.Binary(e, right, operator);
        }

        return e;
    }

    private Expression comparison() {
        Expression e = term();

        while (match(GREATER, GREATER_EQUAL, LESS, LESS_EQUAL)) {
            Token operator = previous();
            Expression right = term();
            e = new Expression.Binary(e, right, operator);
        }

        return e;
    }

    //TODO bitwise operators? Design Note 6

    /// +/-
    private Expression term() {
        Expression e = factor();

        while (match(MINUS, PLUS)) {
            Token operator = previous();
            Expression right = factor();
            e = new Expression.Binary(e, right, operator);
        }

        return e;
    }

    /// × or ÷
    private Expression factor() {
        Expression e = unary();

        while (match(SLASH, STAR)) {
            Token operator = previous();
            Expression right = unary();
            e = new Expression.Binary(e, right, operator);
        }

        return e;
    }

    /// ! or -
    private Expression unary() {
        if (match(BANG, MINUS)) {
            Token operator = previous();
            Expression right = unary();
            return new Expression.Unary(right, operator);
        }

        return call();
    }

    private Expression call() {
        Expression e = primary();

        while (true) {
            if (match(LEFT_PAREN)) e = finishCall(e);
            else break;
        }

        return e;
    }

    /// get function call parameters
    private Expression finishCall(Expression e) {
        List<Expression> args = new ArrayList<>();
        if (!check(RIGHT_PAREN)) {
            do {
                if (args.size() >= 255) {
                    //noinspection ThrowableNotThrown
                    error(peek(), "Can't have more than 255 arguments.");
                }
                args.add(expression());
            }
            while (match(COMMA));
        }

        Token paren = consume(RIGHT_PAREN, "Expect ')' after arguments.");

        return new Expression.Call(e, paren, args);
    }

    /**
     * @return The parsed primary expression.
     * @throws RuntimeError {@link #error(Token, String)} if no expression is found.
     */
    private Expression primary() {
        if (match(FALSE)) return new Expression.Literal(false);
        if (match(TRUE)) return new Expression.Literal(true);
        if (match(NIL)) return new Expression.Literal(null);

        if (match(NUMBER, STRING)) {
            return new Expression.Literal(previous().literal());
        }

        if (match(LEFT_PAREN)) {
            Expression e = expression();
            consume(RIGHT_PAREN, "Expect ')' after expression.");
            return new Expression.Grouping(e);
        }

        if (match(IDENTIFIER)) {
            return new Expression.Variable(previous());
        }

        if (match(BANG_EQUAL, EQUAL_EQUAL)) {
            Token operator = previous();
            comparison();
            throw error(operator, "Expected right-hand expression before binary operator.");
        }

        if (match(PLUS)) {
            Token operator = previous();
            factor();
            throw error(operator, "Expected right-hand expression before binary operator.");
        }

        if (match(STAR, SLASH)) {
            Token operator = previous();
            unary();
            throw error(operator, "Expected right-hand expression before binary operator.");
        }

        if (match(GREATER, GREATER_EQUAL, LESS, LESS_EQUAL)) {
            Token operator = previous();
            term();
            throw error(operator, "Expected right-hand expression before binary operator.");
        }

        if (match(OR)) {
            Token operator = previous();
            and();
            throw error(operator, "Expected right-hand expression before binary operator");
        }

        if (match(AND)) {
            Token operator = previous();
            equality();
            throw error(operator, "Expected right-hand expression before binary operator");
        }

        throw error(peek(), "Expect expression");
    }

    /**
     * Checks if current token has any given types.
     * Consumes token if true.
     *
     * @param types vararg of {@link TokenType} to check the current token against.
     * @return true if the current token has any of the given types, false otherwise.
     * @see #check(TokenType)
     */
    private boolean match(TokenType... types) {
        for (TokenType type : types) {
            if (check(type)) {
                advance();
                return true;
            }
        }
        return false;
    }

    /**
     * Similar to {@link #match(TokenType...)}, except this method throws an error if the token is not of the given
     * type.
     *
     * @param t The token type to check against
     * @param m The error message to throw if the token is not of the given type
     * @return The current token if it is of the given type
     * @throws RuntimeError if the token is not of the given type
     * @see #match(TokenType...)
     */
    private Token consume(TokenType t, String m) {
        if (check(t)) return advance();

        throw error(peek(), m);
    }

    /// Checks current token type against given type. Never consumes token.
    private boolean check(TokenType t) {
        if (isAtEnd()) return false;
        return peek().type() == t;
    }

    /// Consumes and returns current token, and advances current index
    private Token advance() {
        if (!isAtEnd()) current++;
        return previous();
    }

    /// Checks if the current token is {@link TokenType#EOF}, indicating that the end of the token stream has been
    /// reached.
    private boolean isAtEnd() {
        return peek().type() == EOF;
    }

    /**
     * Returns token at index {@link current}, without consuming it. <br>
     * This refers to the token yet to be consumed.
     */
    private Token peek() {
        return tokens.get(current);
    }

    /**
     * Returns token at index {@link current} - 1, without consuming it. <br>
     * This refers to the most recently consumed token.
     */
    private Token previous() {
        return tokens.get(current - 1);
    }

    private ParseError error(Token token, String message) {
        if (!this.repl) Lox.error(token, message);
        return new ParseError();
    }

    /// Allows the parser to recover from an error and prevent cascading errors.
    private void synchronize() {
        advance();

        while (!isAtEnd()) {
            if (previous().type() == SEMICOLON) return;

            switch (peek().type()) {
                case CLASS:
                case FUN:
                case VAR:
                case FOR:
                case IF:
                case WHILE:
                case PRINT:
                case RETURN:
                    return;
            }

            advance();
        }
    }

    private static class ParseError extends RuntimeException {}
}
