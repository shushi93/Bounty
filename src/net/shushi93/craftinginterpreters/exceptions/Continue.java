package net.shushi93.craftinginterpreters.exceptions;

public class Continue extends RuntimeException {

    /**
     * Constructs a new runtime exception with the specified detail
     * message, cause, suppression enabled or disabled, and writable
     * stack trace enabled or disabled.
     *
     * @since 1.7
     */
    public Continue() {
        super(null, null, false, false);
    }
}
