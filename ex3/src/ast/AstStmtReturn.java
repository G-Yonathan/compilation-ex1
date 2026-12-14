package ast;
import symboltable.SymbolTable;
import types.Type;
import types.TypeFunction;
import types.TypeVoid;
import types.Types;

public class AstStmtReturn extends AstStmt
{
	/*****************/
	/*  return [exp] */
	/*****************/
	public AstExp exp;

	/*******************/
	/*  CONSTRUCTOR(S) */
	/*******************/
	public AstStmtReturn(AstExp exp)
	{
		/******************************/
		/* SET A UNIQUE SERIAL NUMBER */
		/******************************/
		serialNumber = AstNodeSerialNumber.getFresh();

		/***************************************/
		/* PRINT CORRESPONDING DERIVATION RULE */
		/***************************************/
		if (exp == null) System.out.print("====================== stmt -> RETURN SEMICOLON\n");
		else             System.out.print("====================== stmt -> RETURN exp SEMICOLON\n");

		/*******************************/
		/* COPY INPUT DATA MEMBERS ... */
		/*******************************/
		this.exp = exp;
	}

	/********************************************************/
	/* The printing message for a return statement AST node */
	/********************************************************/
	public void printMe()
	{
		/****************************************/
		/* AST NODE TYPE = AST RETURN STATEMENT */
		/****************************************/
		System.out.print("AST NODE RETURN STMT\n");

		/*****************************/
		/* RECURSIVELY PRINT exp ... */
		/*****************************/
		if (exp != null) exp.printMe();

		/***************************************/
		/* PRINT Node to AST GRAPHVIZ DOT file */
		/***************************************/
		AstGraphviz.getInstance().logNode(serialNumber, "RETURN");

		/****************************************/
		/* PRINT Edges to AST GRAPHVIZ DOT file */
		/****************************************/
		if (exp != null) AstGraphviz.getInstance().logEdge(serialNumber,exp.serialNumber);
	}

	public Type semantMe() throws SemanticError
	{
		TypeFunction function = SymbolTable.getInstance().getCurrentFunction();
		if (function == null)
		{
			throw new SemanticError(line);
		}

		Type expectedType = function.returnType;
		if (exp == null)
		{
			if (expectedType != TypeVoid.getInstance())
			{
				throw new SemanticError(line);
			}
		}
		else if (expectedType == TypeVoid.getInstance()
				|| !Types.canAssign(expectedType, exp.semantMe()))
		{
			throw new SemanticError(line);
		}
		return null;
	}
}
