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
        Object g = values.getOrDefault(name.lexeme(), null);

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
}
