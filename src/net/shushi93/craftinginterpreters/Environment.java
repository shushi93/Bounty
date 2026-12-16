package net.shushi93.craftinginterpreters;

import net.shushi93.craftinginterpreters.exceptions.RuntimeError;

import java.util.HashMap;
import java.util.Map;

class Environment {
    /// The enclosing (or outer) environment
    final Environment enclosing;
    /// Stores variable <~> value bindings>
    private final Map<String, Object> values = new HashMap<>();

    Environment() {
        this.enclosing = null;
    }

    Environment(Environment enclosing) {
        this.enclosing = enclosing;
    }

    /// Defines a variable in current environment by adding to a Map
    void define(String name, Object value) {
        values.put(name, value);
    }

    /// Checks if the variable exists in current environment (local scope).
    /// If it does, it checks whether it as initialised, and returns an error if not.
    /// Else, it recursively checks the enclosing environment (outer scope) for the variable.
    Object get(Token name) {
        String v = name.lexeme();

        if (values.containsKey(v)) {
            Object value = values.get(v);
            if (value == NULL.class) throw new RuntimeError("Uninitialised variable '" + v + "'.", name);
            return value;
        }

        if (enclosing != null) {
            return enclosing.get(name);
        }
        throw new RuntimeError("Undefined variable '" + v + "'.", name);
    }

    void assign(Token name, Object value) {
        if (values.containsKey(name.lexeme())) {
            values.put(name.lexeme(), value);
            return;
        }

        if (enclosing != null) {
            enclosing.assign(name, value);
            return;
        }

        throw new RuntimeError("Undefined variable '" + name.lexeme() + "'.", name);
    }

    /// Sentinel class to allow differentiating between uninitialised and null values
    static final class NULL {}
}
