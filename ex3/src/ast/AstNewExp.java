package ast;
import types.*;

public class AstNewExp extends AstNode
{
	public AstType type;
	public AstExp exp;

	/******************/
	/* CONSTRUCTOR(S) */
	/******************/
	public AstNewExp(AstType type, AstExp exp)
	{
		/******************************/
		/* SET A UNIQUE SERIAL NUMBER */
		/******************************/
		serialNumber = AstNodeSerialNumber.getFresh();

		/***************************************/
		/* PRINT CORRESPONDING DERIVATION RULE */
		/***************************************/
		if (exp == null) System.out.print("====================== newExp -> NEW type\n");
		else             System.out.print("====================== newExp -> NEW type LBRACK exp RBRACK\n");

		/*******************************/
		/* COPY INPUT DATA MEMBERS ... */
		/*******************************/
		this.type = type;
		this.exp = exp;
	}

	/***********************************************/
	/* The printing message for a new exp AST node */
	/***********************************************/
	public void printMe()
	{
		/*********************************/
		/* AST NODE TYPE = AST NEW EXP   */
		/*********************************/
		System.out.print("AST NODE NEW EXP\n");

		/*************************************/
		/* RECURSIVELY PRINT type + exp ...  */
		/*************************************/
		if (type != null) type.printMe();
		if (exp  != null) exp.printMe();

		/***************************************/
		/* PRINT Node to AST GRAPHVIZ DOT file */
		/***************************************/
		String label;
		if (exp == null) label = "NEW";
		else             label = "NEW\n[ ]";
		AstGraphviz.getInstance().logNode(serialNumber, label);

		/****************************************/
		/* PRINT Edges to AST GRAPHVIZ DOT file */
		/****************************************/
		if (type != null) AstGraphviz.getInstance().logEdge(serialNumber,type.serialNumber);
		if (exp  != null) AstGraphviz.getInstance().logEdge(serialNumber,exp.serialNumber);
	}

	public Type semantMe() throws SemanticError {
		Type t = type.semantMe();
		if (t == null) throw new SemanticError(line);
		// new T : T must be a class
		if (exp == null) {
			if (!t.isClass()) throw new SemanticError(line);
			return t;
		}
		Type e = exp.semantMe();
		// new T[e] : T not void, e is int, constant e > 0
		if (t == TypeVoid.getInstance()) throw new SemanticError(line);
		if (e != TypeInt.getInstance()) throw new SemanticError(line);
		Integer constantSize = exp.constantIntValue();
		if (constantSize != null && constantSize <= 0) throw new SemanticError(line);
		
		// anonymous array over T - canAssign accepts it into any array type over exactly T
		return new TypeArray(null, t);
	}
}
