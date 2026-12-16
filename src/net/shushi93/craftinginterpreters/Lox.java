package net.shushi93.craftinginterpreters;

import net.shushi93.craftinginterpreters.exceptions.RuntimeError;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import static net.shushi93.craftinginterpreters.TokenType.EOF;

public class Lox {
    private static final Interpreter interpreter = new Interpreter();
    static boolean hadError = false;
    static boolean debug = false;
    static boolean hadRuntimeError = false;

    /**
     * jlox command accepts a single argument, throwing an error if more than one is provided. <br>
     * Runs the REPL if no arguments are provided <br>
     * Runs the provided file if an argument is provided.
     *
     * @param args The file to run, runs REPL if empty.
     */
    static void main(String[] args) throws IOException {
        String fileName = null;
        if (args.length > 2) {
            System.err.println("Usage: jlox [script] [debug]");
            System.exit(64);
        }

        for (String arg : args) {
            if (arg.equals("-d")) {
                debug = true;
            }
            else {
                if (fileName != null) {
                    System.err.println("Usage: jlox [script] [debug]");
                    System.exit(64);
                }
                fileName = arg;
            }
        }

        if (fileName != null) {
            runFile(fileName);
        }
        else {
            runPrompt();
        }
    }

    /**
     * Reads file and runs it
     *
     * @param fileName Name/Path of the file
     */
    private static void runFile(String fileName) throws IOException {
        byte[] bytes = Files.readAllBytes(Paths.get(fileName));
        run(new String(bytes, Charset.defaultCharset()));

        // Indicate and error with an exit code
        if (hadError) System.exit(65);
        if (hadRuntimeError) System.exit(70);
    }

    /**
     * REPL, terminated by null character (Ctrl+D) <br>
     * Reads single line of input from the user using {@link BufferedReader} and executes it immediately.
     */
    private static void runPrompt() throws IOException {
        InputStreamReader input = new InputStreamReader(System.in);
        BufferedReader reader = new BufferedReader(input);

        while (true) {
            System.out.print(">> ");
            String line = reader.readLine();
            if (line == null || line.equals("exit")) break; //ends REPL
            try {
                Scanner scanner = new Scanner(line);
                List<Token> tokens = scanner.scanTokens();

                Parser p = new Parser(tokens);
                Expression e = p.parseExpression();

                interpreter.interpret(e);


            } catch (NullPointerException _) {
                hadError = false;
                run(line);
            } finally {
                hadError = false; // reset flag so REPL doesn't terminate on error
            }
        }
    }

    /**
     * Runs the scanner/lexer
     * and prints the tokens read to the console.
     *
     * @param src Source code
     */
    private static void run(String src) {
        Scanner scanner = new Scanner(src); //Custom scanner, not java.util.Scanner
        List<Token> tokens = scanner.scanTokens();

        Parser parser = new Parser(tokens);
        List<Statement> statements = parser.parse();

        if (debug) {
            for (Token t : tokens) {
                System.out.println(t);
            }

            System.out.println("AST: " + new ASTPrinter().print(statements));
        }

        if (hadError) return;

        interpreter.interpret(statements);
    }

    /// @see #report(int, String, String)
    /// @see #error(Token, String)
    static void error(int line, String message) {
        report(line, "", message);
    }

    /**
     * Reports an error to the console, and sets the {@link #hadError} flag to true. <br>
     * e.g. [line 1] Error at '$': Unexpected character.
     *
     * @param line  The line the error occurred on
     * @param where Error location
     */
    private static void report(int line, String where, String message) {
        System.err.printf("[line %d] Error %s: %s \n", line, where, message);
        hadError = true;
    }

    /**
     * Reports token as well as line information
     *
     * @see #error(int, String)
     * @see #report(int, String, String)
     */
    static void error(Token t, String m) {
        if (t.type() == EOF) {
            report(t.line(), "at end", m);
        }
        else {
            report(t.line(), "at '" + t.lexeme() + "'", m);
        }
    }

    /// Indicate to the user that a runtime error occurred
    static void runtimeError(RuntimeError e) {
        System.err.println(
                e.getMessage() + "\n"
                        + "[line " + e.token.line() + "]"
        );

        hadRuntimeError = true;
    }
}