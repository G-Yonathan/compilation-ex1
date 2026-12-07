   
import java.io.*;
import java.io.PrintWriter;
import java_cup.runtime.Symbol;
import ast.*;

public class Main
{
	static public void main(String argv[])
	{
		Lexer l;
		Parser p;
		Symbol s;
		AstProgram ast;
		FileReader fileReader;
		PrintWriter fileWriter;
		String inputFileName = argv[0];
		String outputFileName = argv[1];
		
		try
		{
			/* Initialize a file reader */
			fileReader = new FileReader(inputFileName);

			/* Initialize a file writer */
			fileWriter = new PrintWriter(outputFileName);
			
			/* Initialize a new lexer */
			l = new Lexer(fileReader);
			
			/* Initialize a new parser */
			p = new Parser(l, fileWriter);

			/* Parsing */
			try {
				ast = (AstProgram) p.parse().value;
			}
			catch (Error e) {
				/* the lexer encountered an error */
				fileWriter.print("ERROR");
				fileWriter.close();
				return;
			}
			
			try {
				ast.semantMe();
				fileWriter.print("OK");
			}
			catch (SemanticError e) {
				fileWriter.print("ERROR(" + e.line + ")");
			}
			
			/* Close output file */
			fileWriter.close();
    	}
			     
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}
}


