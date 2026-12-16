package net.shushi93.craftinginterpreters;

import org.jetbrains.annotations.NotNull;

/**
 * <blockquote>A lexical token is a string with an assigned and thus identified meaning</blockquote>
 * <a href="https://en.wikipedia.org/wiki/Lexical_analysis#Token">Wikipedia | Lexical_analysis#Token</a>
 */
public record Token(TokenType type, String lexeme, Object literal, int line) {

    /**
     * e.g.
     * <blockquote>
     * IDENTIFIER int null <br>
     * IDENTIFIER i null <br>
     * EQUAL = null <br>
     * NUMBER 0 0.0 <br>
     * EOF  null <br>
     * </blockquote>
     * for: <br> "int i = 0"
     */
    @Override
    public @NotNull String toString() {
        return type + " " + lexeme + " " + literal;
    }
}
