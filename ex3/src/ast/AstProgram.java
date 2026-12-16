package ast;
import symboltable.SymbolTable;
import types.Type;

public class AstProgram extends AstNode
{
	/****************/
	/* DATA MEMBERS */
	/****************/
	public AstDec head;
	public AstProgram tail;

	/******************/
	/* CONSTRUCTOR(S) */
	/******************/
	public AstProgram(AstDec head, AstProgram tail, int line)
	{
		/******************************/
		/* SET A UNIQUE SERIAL NUMBER */
		/******************************/
		serialNumber = AstNodeSerialNumber.getFresh();

		/***************************************/
		/* PRINT CORRESPONDING DERIVATION RULE */
		/***************************************/
		if (tail != null) System.out.print("====================== program -> dec program\n");
		if (tail == null) System.out.print("====================== program -> dec        \n");

		/*******************************/
		/* COPY INPUT DATA MEMBERS ... */
		/*******************************/
		this.head = head;
		this.tail = tail;
		this.line = line;
	}

	/**********************************************/
	/* The printing message for a program AST node */
	/**********************************************/
	public void printMe()
	{
		/*******************************/
		/* AST NODE TYPE = AST PROGRAM */
		/*******************************/
		System.out.print("AST NODE PROGRAM\n");

		/*************************************/
		/* RECURSIVELY PRINT HEAD + TAIL ... */
		/*************************************/
		if (head != null) head.printMe();
		if (tail != null) tail.printMe();

		/**********************************/
		/* PRINT to AST GRAPHVIZ DOT file */
		/**********************************/
		AstGraphviz.getInstance().logNode(
				serialNumber,
			"PROGRAM");

		/****************************************/
		/* PRINT Edges to AST GRAPHVIZ DOT file */
		/****************************************/
		if (head != null) AstGraphviz.getInstance().logEdge(serialNumber,head.serialNumber);
		if (tail != null) AstGraphviz.getInstance().logEdge(serialNumber,tail.serialNumber);
	}

	public Type semantMe() throws SemanticError
	{
		SymbolTable.getInstance();
		if (head != null) head.semantMe();
		if (tail != null) tail.semantMe();
		return null;
	}

}
