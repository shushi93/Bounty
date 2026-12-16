package net.shushi93.craftinginterpreters.tool;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/// Generates the classes required for the AST.
public class GenerateAST {
    /// @param args the fully qualified name of the output directory, only one argument is accepted
    @Deprecated
    static void main(String[] args) throws IOException {
        if (args.length != 1) {
            System.err.println("Usage: generate_ast <output directory>");
            System.exit(64);
        }

        String outputDir = args[0];


        defineAst(outputDir, "Expression", Arrays.asList(
                "Assign : Token name, Expression value",
                "Binary : Expression left, Expression right, Token operator",
                "Call : Expression callee, Token paren, List<Expression> arguments",
                "Grouping : Expression expression",
                "Literal : Object value",
                "Unary : Expression right, Token operator",
                "Variable : Token name",
                "Logical : Expression left, Token operator, Expression right",
                "Ternary : Expression condition, Expression thenBranch, Expression elseBranch"
        ));

        defineAst(outputDir, "Statement", Arrays.asList(
                "Expr : Expression expression",
                "Print : Expression expression",
                "Return : Token keyword, Expression value",
                "Var : Token name, Expression initializer",
                "Block : List<Statement> statements",
                "Function : Token name, List<Token> params, List<Statement> body",
                "If : Expression condition, Statement thenBranch, Statement elseBranch",
                "While : Expression condition, Statement body",
                "Break : Token keyword",
                "Continue : Token keyword"
        ));
    }

    /**
     * Defines the AST classes for the given base name and types.
     *
     * @param outputDir The directory to output the generated classes to.
     * @param baseName  The name of the class and file that holds the AST classes.
     * @param types     The AST classes to generate, containing the type name and their fields.
     * @see #defineVisitor(PrintWriter, String, List)
     * @see #defineType(PrintWriter, String, String, String)
     */
    private static void defineAst(String outputDir, String baseName, List<String> types) throws IOException {
        String path = outputDir + "/" + baseName + ".java";
        var writer = new PrintWriter(path, StandardCharsets.UTF_8);

        writer.println("package net.shushi93.craftinginterpreters;");
        writer.println();
        writer.println("import java.util.List;");
        writer.println();
        writer.println("abstract class " + baseName + " {");

        defineVisitor(writer, baseName, types);

        // The AST classes.
        for (String type : types) {
            String className = type.split(":")[0].trim();
            String fields = type.split(":")[1].trim();

            defineType(writer, baseName, className, fields);
        }

        writer.println();
        writer.println("  abstract <R> R accept(Visitor<R> visitor);"); //declares abstract accept method for the visitor pattern

        writer.println("}");
        writer.close();
    }

    /**
     * Visitor to allow for double dispatch on the AST nodes. <br>
     * Iterates through all subclasses of the base class and generates a visit method for each one. <br>
     *
     * @see #defineAst(String, String, List)
     * @see #defineType(PrintWriter, String, String, String)
     */
    private static void defineVisitor(PrintWriter writer, String baseName, List<String> types) {
        writer.println("  interface Visitor<R> {");

        for (String type : types) {
            String typeName = type.split(":")[0].trim();
            writer.println("    R visit" + typeName + baseName + "(" + typeName + " " + baseName.toLowerCase() + ");");
        }

        writer.println("  }");
    }

    /**
     * Writes each class of the AST to the base class.
     *
     * @param writer    The writer of the file to write to.
     * @param baseName  The name of the base class.
     * @param className The name of the type to write.
     * @see #defineAst(String, String, List)
     * @see #defineVisitor(PrintWriter, String, List)
     */
    private static void defineType(PrintWriter writer, String baseName, String className, String fieldList) {
        writer.println("  static class " + className + " extends " + baseName + " {");

        // Constructor
        writer.println("    " + className + "(" + fieldList + ") {");

        // Store parameters in fields
        String[] fields = fieldList.split(", ");
        for (String field : fields) {
            String name = field.split(" ")[1];
            writer.println("      this." + name + " = " + name + ";");
        }
        writer.println("    }");

        writer.println();
        writer.println("    @Override");
        writer.println("    <R> R accept(Visitor<R> visitor) {"); // Overridden accept method for the visitor pattern
        writer.println("      return visitor.visit" + className + baseName + "(this);");
        writer.println("    }");

        // Fields
        for (String field : fields) {
            writer.println("    final " + field + ";");
        }

        writer.println("  }");
    }
}
