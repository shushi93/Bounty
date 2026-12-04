package net.shushi93.craftinginterpreters;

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

    void define(String name, Object value) {
        values.put(name, value);
    }

    Object get(Token name) {
        String v = name.lexeme();
        Object g = values.get(v);

        if (!values.containsKey(v)) throw new RuntimeError("Undefined variable '" + v + "'.", name);
        else if (g == NULL.class) throw new RuntimeError("Uninitialised variable '" + v + "'.", name);
        else return g;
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
    static class NULL {}
}
