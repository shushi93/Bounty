package net.shushi93.craftinginterpreters;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static java.util.Map.entry;
import static net.shushi93.craftinginterpreters.TokenType.*;

class Scanner {
    private static final Map<String, TokenType> keywords = new HashMap<>(
            Map.ofEntries(
                    entry("and", AND),
                    entry("class", CLASS),
                    entry("else", ELSE),
                    entry("false", FALSE),
                    entry("for", FOR),
                    entry("fun", FUN),
                    entry("if", IF),
                    entry("nil", NIL),
                    entry("or", OR),
                    entry("print", PRINT),
                    entry("return", RETURN),
                    entry("super", SUPER),
                    entry("this", THIS),
                    entry("true", TRUE),
                    entry("var", VAR),
                    entry("while", WHILE)
            )
    );
    private final String src;
    private final List<Token> tokens = new ArrayList<>();
    private int line = 1;
    private int current = 0; //character currently being considered
    private int start = 0; //first character of the lexeme being scanned

    Scanner(String src) {
        this.src = src;
    }

    /**
     * Scans all the token in the source code
     *
     * @return A {@link List} containing all the tokens in the source code, and adds an {@link TokenType#EOF} token at the tail.
     */
    List<Token> scanTokens() {
        while (!isAtEnd()) {
            start = current;
            scanToken();
        }

        tokens.add(new Token(EOF, "", null, line)); //adds EOF token after scanner runs out of characters
        return tokens;
    }

    /**
     * Checks if all characters are consumed.
     */
    private boolean isAtEnd() {
        return current >= src.length();
    }

    /**
     * Checks the current token and adds it to the token list.
     *
     * @see #scanToken()
     * @see #addToken(TokenType, Object)
     */
    private void scanToken() {
        char c = advance();
        switch (c) {
            case '(':
                addToken(LEFT_PAREN);
                break;
            case ')':
                addToken(RIGHT_PAREN);
                break;
            case '{':
                addToken(LEFT_BRACE);
                break;
            case '}':
                addToken(RIGHT_BRACE);
                break;
            case ',':
                addToken(COMMA);
                break;
            case '.':
                addToken(DOT);
                break;
            case '-':
                addToken(MINUS);
                break;
            case '+':
                addToken(PLUS);
                break;
            case ';':
                addToken(SEMICOLON);
                break;
            case '*':
                addToken(STAR);
                break;
            case '!':
                addToken(matchEquals() ? BANG_EQUAL : BANG);
                break;
            case '=':
                addToken(matchEquals() ? EQUAL_EQUAL : EQUAL);
                break;
            case '<':
                addToken(matchEquals() ? LESS_EQUAL : LESS);
                break;
            case '>':
                addToken(matchEquals() ? GREATER_EQUAL : GREATER);
                break;
            case '/':
                if (match('/')) {
                    // A comment goes until the end of the line.
                    while (peek() != '\n' && !isAtEnd()) {
                        advance();
                    }
                } else if (match('*')) { /* Multi-line comment */
                    int level = 1; // nesting level of comments
                    char p; // previous character

                    while (true) {

                        while (peek() != '*' && peek() != '/' && !isAtEnd()) {
                            if (peek() == '\n') line++;
                            advance();
                        }

                        if (isAtEnd()) {
                            Lox.error(line, "Cannot find end of comment");
                            break;
                        } else p = advance();

                        if (p == '*' && match('/')) { // if there is a '/' after '*', then nesting level decreases by 1, and comment may end
                            level--;
                            if (level == 0) break; // end comment
                        } else if (p == '/' && match('*')) level++; // nested comment
//                        else advance();
                    }
                } else addToken(SLASH);

                break;
            case ' ':
            case '\r':
            case '\t':
                // Ignore whitespace.
                break;

            case '\n':
                line++;
                break;
            case '"':
                string();
                break;
            case '?':
                addToken(QUESTION_MARK);
                break;
            case ':':
                addToken(COLON);
                break;
            default:
                if (isDigit(c)) {
                    number();
                } else if (isAlpha(c)) {
                    identifier();
                } else {
                    Lox.error(line, "Unexpected character.");
                }
                break;
        }
    }

    /**
     * Consumes next character in source file and returns it.
     */
    private char advance() {
        return src.charAt(current++);
    }

    /**
     * Creates token based on text for lexeme for non-literals.
     *
     * @see #addToken(TokenType, Object)
     */
    private void addToken(TokenType type) {
        addToken(type, null);
    }


    /**
     * @param type The type of the token to be created, such as LEFT_PAREN, STRING, etc.
     * @see #addToken(TokenType)
     */
    private void addToken(TokenType type, Object literal) {
        String text = src.substring(start, current);
        tokens.add(new Token(type, text, literal, line));
    }

    /**
     * Check if next character changes lexeme, and consumes if it does. <br>
     * e.g. '>' & '>='
     */
    private boolean match(char expected) {
        if (isAtEnd()) return false;
        if (src.charAt(current) != expected) return false;

        current++;
        return true;
    }

    /**
     * @return {@link #match(char)} for character '='
     */
    private boolean matchEquals() {
        return match('=');
    }

    /**
     * Checks current character without consuming it.
     *
     * @return Character peeked at, or null if at the end of the source.
     * @see #peekNext()
     */
    private char peek() {
        if (isAtEnd()) return '\0';
        return src.charAt(current);
    }

    /**
     * Peeks the next character without consuming it nor the current character.
     *
     * @see #peek()
     */
    private char peekNext() {
        if (current + 1 >= src.length()) return '\0';
        return src.charAt(current + 1);
    }

    /**
     * Handles string literals' functionality
     */
    private void string() {
        while (peek() != '"' && !isAtEnd()) {
            if (peek() == '\n') line++;
            advance();
        }

        if (isAtEnd()) { //String did not close, as scanner reached the end of the lexeme but found no closing '"'
            Lox.error(line, "Unterminated string.");
            return;
        }

        // The closing '"'
        advance();

        // Trim the surrounding quotes.
        String value = src.substring(start + 1, current - 1);
        addToken(STRING, value);
    }

    /**
     * @param c The character to check
     * @return Whether the character is a digit or not
     */
    private boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    /// Scans and consumes the number, until before decimal point
    private void number() {
        while (isDigit(peek())) advance();

        if (peek() == '.' && isDigit(peekNext())) {
            // Consume the "."

            do advance(); // Consumes at least one digit after the decimal point
            while (isDigit(peek()));
        }

        addToken(NUMBER, Double.parseDouble(src.substring(start, current)));
    }

    /// Checks of identifies and reserved keywords, while allowing other words to function as variable names
    /// <br> e.g. or and orchid, allowing or in orchid to not be considered an identifier
    private void identifier() {
        while (isAlphaNumeric(peek())) advance();

        String text = src.substring(start, current); // gets the identifier
        TokenType type = keywords.get(text);
        if (type == null) type = IDENTIFIER; // assigns it as a user-defined identifier if it is not a reserved keyword
        addToken(type);
    }

    /**
     * Checks if character is an alphabet or an underscore
     */
    private boolean isAlpha(char c) {
        return (c >= 'a' && c <= 'z') ||
                (c >= 'A' && c <= 'Z') ||
                c == '_';
    }

    /**
     * @see #isAlpha(char)
     * @see #isDigit(char)
     */
    private boolean isAlphaNumeric(char c) {
        return isAlpha(c) || isDigit(c);
    }
}
