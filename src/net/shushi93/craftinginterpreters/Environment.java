package net.shushi93.craftinginterpreters;

import java.util.HashMap;
import java.util.Map;

class Environment {
    private final Map<String, Object> values = new HashMap<>();// Stores variable <~> value bindings>

    void define(String name, Object value) {
        values.put(name, value);
    }

    Object get(Token name) {
        Object g = values.getOrDefault(name.lexeme(), null);

        if (g == null) throw new RuntimeError("Undefined variable '" + name.lexeme() + "'.", name);
        else return g;
    }
}
