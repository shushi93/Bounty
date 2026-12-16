package net.shushi93.craftinginterpreters.exceptions;

import net.shushi93.craftinginterpreters.Token;

public class RuntimeError extends RuntimeException {
    public final Token token;

    /**
     * Constructs a new runtime exception with the specified detail message.
     * The cause is not initialized, and may subsequently be initialized by a
     * call to {@link #initCause}.
     *
     * @param message the detail message. The detail message is saved for
     *                later retrieval by the {@link #getMessage()} method.
     * @param token   the token that caused the error. Used to alert the user where to fix their code.
     */
    public RuntimeError(String message, Token token) {
        super(message);
        this.token = token;
    }
}
