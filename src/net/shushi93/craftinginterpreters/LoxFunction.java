package net.shushi93.craftinginterpreters;

import net.shushi93.craftinginterpreters.exceptions.Return;

import java.util.List;

class LoxFunction implements LoxCallable {
    private final Statement.Function declaration;
    private final Environment closure;

    LoxFunction(Statement.Function declaration, Environment closure) {
        this.declaration = declaration;
        this.closure = closure;
    }

    @Override
    public int arity() {
        return declaration.params.size();
    }

    @Override
    public Object call(Interpreter interpreter, List<Object> arguments) {
        var env = new Environment(closure);
        for (int i = 0; i < declaration.params.size(); i++) {
            env.define(declaration.params.get(i).lexeme(), arguments.get(i));
        }
        try {
            interpreter.executeBlock(declaration.body, env);
        } catch (Return e) {
            return e.value;
        }
        return null;
    }

    @Override
    public String toString() {
        return "<fn> " + declaration.name.lexeme() + ">";
    }
}
