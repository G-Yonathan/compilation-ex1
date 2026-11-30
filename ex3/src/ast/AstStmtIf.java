package ast;
import types.*;
import symboltable.*;

public class AstStmtIf extends AstStmt
{
	/*******************************************/
	/*  if (cond) { body } [else { elseBody }] */
	/*******************************************/
	public AstExp cond;
	public AstStmtList body;
	public AstStmtList elseBody;

	/*******************/
	/*  CONSTRUCTOR(S) */
	/*******************/
	public AstStmtIf(AstExp cond, AstStmtList body, AstStmtList elseBody)
	{
		/******************************/
		/* SET A UNIQUE SERIAL NUMBER */
		/******************************/
		serialNumber = AstNodeSerialNumber.getFresh();

		/***************************************/
		/* PRINT CORRESPONDING DERIVATION RULE */
		/***************************************/
		if (elseBody == null)
			System.out.print("====================== stmt -> IF LPAREN exp RPAREN LBRACE stmtList RBRACE\n");
		else
			System.out.print("====================== stmt -> IF LPAREN exp RPAREN LBRACE stmtList RBRACE ELSE LBRACE stmtList RBRACE\n");

		/*******************************/
		/* COPY INPUT DATA MEMBERS ... */
		/*******************************/
		this.cond = cond;
		this.body = body;
		this.elseBody = elseBody;
	}

	/*****************************************************/
	/* The printing message for an if statement AST node */
	/*****************************************************/
	public void printMe()
	{
		/************************************/
		/* AST NODE TYPE = AST IF STATEMENT */
		/************************************/
		System.out.print("AST NODE IF STMT\n");

		/************************************************/
		/* RECURSIVELY PRINT cond + body + elseBody ... */
		/************************************************/
		if (cond     != null) cond.printMe();
		if (body     != null) body.printMe();
		if (elseBody != null) elseBody.printMe();

		/***************************************/
		/* PRINT Node to AST GRAPHVIZ DOT file */
		/***************************************/
		String label;
		if (elseBody == null) label = "IF\n(cond) {body}";
		else                  label = "IF\n(cond) {body}\nelse {elseBody}";
		AstGraphviz.getInstance().logNode(serialNumber, label);

		/****************************************/
		/* PRINT Edges to AST GRAPHVIZ DOT file */
		/****************************************/
		if (cond     != null) AstGraphviz.getInstance().logEdge(serialNumber,cond.serialNumber);
		if (body     != null) AstGraphviz.getInstance().logEdge(serialNumber,body.serialNumber);
		if (elseBody != null) AstGraphviz.getInstance().logEdge(serialNumber,elseBody.serialNumber);
	}

	public Type semantMe() throws SemanticError
	{
		// check that the condition is int
		if (cond.semantMe() != TypeInt.getInstance()) {
			throw new SemanticError(line);
		}
		// begin a new scope for the if body
		SymbolTable.getInstance().beginScope();
		if (body != null) {
			body.semantMe();
		}
		// end the scope for the if body
		SymbolTable.getInstance().endScope();
		// begin a new scope for the else body
		SymbolTable.getInstance().beginScope();
		if (elseBody != null) {
			elseBody.semantMe();
		}
		// end the scope for the else body
		SymbolTable.getInstance().endScope();
		return null;
	}
}
