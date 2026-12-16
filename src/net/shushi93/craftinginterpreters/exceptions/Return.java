package net.shushi93.craftinginterpreters.exceptions;

import org.jetbrains.annotations.Nullable;

public class Return extends RuntimeException {
    public final Object value;

    /**
     * Constructs a new runtime exception with the specified detail
     * message, cause, suppression enabled or disabled, and writable
     * stack trace enabled or disabled.
     *
     * <p>
     * Also includes an optional value that can be null
     *
     * @since 1.7
     */
    public Return(@Nullable Object value) {
        super(null, null, false, false);
        this.value = value;
    }
}
