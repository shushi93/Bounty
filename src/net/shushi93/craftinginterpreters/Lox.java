package net.shushi93.craftinginterpreters;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import static net.shushi93.craftinginterpreters.TokenType.EOF;

public class Lox {
    static boolean hadError = false;
    static boolean debug = false;

    /**
     * jlox command accepts a single argument, throwing an error if more than one is provided. <br>
     * Runs the REPL if no arguments are provided <br>
     * Runs the provideed file if an argument is provided.
     *
     * @param args The file to run, runs REPL if empty.
     */
    static void main(String[] args) throws IOException {
        if (args.length > 2) { //Checks if too many arguments are provided.
            System.out.println("Usage: jlox [script] [debug]");
            System.exit(64);
        } else if (args.length == 2) {
            if (args[0].equals("-d")) {
                debug = true;
                runFile(args[1]);
            } else if (args[1].equals("-d")) {
                debug = true;
                runFile(args[0]);
            } else {
                System.out.println("Usage: jlox [script] [debug]");
                System.exit(64);
            }
        } else if (args.length == 1) { //Compiles and runs the provided file
            if (args[0].equals("-d")) {
                debug = true;
                runPrompt();
            } else {
                runFile(args[0]);
            }
        } else { //runs REPL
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
        if (hadError) System.exit(65);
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
            if (line == null) break; //ends REPL
            run(line);
            hadError = false; // reset flag so REPL doesn't terminate on error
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
        Expression e = parser.parse();

        if (debug) {
            for (Token t : tokens) {
                System.out.println(t);
            }
        }

        if (hadError) return;

        System.out.println(new ASTPrinter().print(e));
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
        } else {
            report(t.line(), "at '" + t.lexeme() + "'", m);
        }
    }
}