package ast;
import types.*;
import symboltable.*;

public class AstCallExp extends AstNode
{
	public AstVar var;
	public String id;
    public AstExpList list;

	/******************/
	/* CONSTRUCTOR(S) */
	/******************/
	public AstCallExp(AstVar var, String id, AstExpList list)
	{
		/******************************/
		/* SET A UNIQUE SERIAL NUMBER */
		/******************************/
		serialNumber = AstNodeSerialNumber.getFresh();

		/***************************************/
		/* PRINT CORRESPONDING DERIVATION RULE */
		/***************************************/
		if (var == null && list == null)
			System.out.print("====================== callExp -> ID LPAREN RPAREN\n");
		else if (var == null)
			System.out.print("====================== callExp -> ID LPAREN expList RPAREN\n");
		else if (list == null)
			System.out.print("====================== callExp -> var DOT ID LPAREN RPAREN\n");
		else
			System.out.print("====================== callExp -> var DOT ID LPAREN expList RPAREN\n");

		/*******************************/
		/* COPY INPUT DATA MEMBERS ... */
		/*******************************/
		this.var = var;
		this.id = id;
		this.list = list;
	}

	/************************************************/
	/* The printing message for a call exp AST node */
	/************************************************/
	public void printMe()
	{
		/*********************************/
		/* AST NODE TYPE = AST CALL EXP  */
		/*********************************/
		System.out.print("AST NODE CALL EXP\n");

		/************************************/
		/* RECURSIVELY PRINT var + list ... */
		/************************************/
		if (var  != null) var.printMe();
		if (list != null) list.printMe();

		/***************************************/
		/* PRINT Node to AST GRAPHVIZ DOT file */
		/***************************************/
		String label;
		if (var == null) label = String.format("CALL\n%s(...)",id);
		else             label = String.format("CALL\n...%s(...)",id);
		AstGraphviz.getInstance().logNode(serialNumber, label);

		/****************************************/
		/* PRINT Edges to AST GRAPHVIZ DOT file */
		/****************************************/
		if (var != null) AstGraphviz.getInstance().logEdge(serialNumber,var.serialNumber);
		if (list  != null) AstGraphviz.getInstance().logEdge(serialNumber,list.serialNumber);
	}

	public Type semantMe() throws SemanticError {
		SymbolTable symbolTable = SymbolTable.getInstance();
		TypeFunction f;
		// foo(...) : plain call. look the name up where the call is written
		if (var == null) {
			SymbolTableEntry entry = symbolTable.findEntry(id);
			if (entry == null) {
				throw new SemanticError(line);
			}
			if (entry.kind != SymbolKind.FUNC) {
				throw new SemanticError(line);
			}
			f = (TypeFunction) entry.type;
		}

		// bar.foo(...) : method call. look the name up in the class of the object
		else {
			Type t = var.semantMe();
			// bar must be class
			if (t == null || !t.isClass()) {
				throw new SemanticError(line);
			}
			TypeClassVarDec member = ((TypeClass) t).findMember(id);
			// bar must have a method called foo
			if (member == null || !(member.t instanceof TypeFunction)) {
				throw new SemanticError(line);
			}
			f = (TypeFunction) member.t;
		}

		// check the arguments
		TypeList params = f.params;
		AstExpList args = list;
		while (params != null && args != null) {
			if (!Types.canAssign(params.head, args.exp.semantMe())) {
				throw new SemanticError(line);
			}
			params = params.tail;
			args = args.list;
		}
		// check that the number of arguments is correct
		if (params != null || args != null) {
			throw new SemanticError(line);
		}

		// return the return type of the function
		return f.returnType;
	}
}
