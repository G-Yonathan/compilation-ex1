package ast;
import types.*;

public class AstExpBinop extends AstExp
{
	/*********************/
	/* BINARY OPERATORS  */
	/*********************/
	public static final int PLUS   = 0;
	public static final int MINUS  = 1;
	public static final int TIMES  = 2;
	public static final int DIVIDE = 3;
	public static final int LT     = 4;
	public static final int GT     = 5;
	public static final int EQ     = 6;
	public static final int AND    = 7;
	public static final int OR     = 8;

	int op;
	public AstExp left;
	public AstExp right;
	
	/******************/
	/* CONSTRUCTOR(S) */
	/******************/
	public AstExpBinop(AstExp left, AstExp right, int op)
	{
		/******************************/
		/* SET A UNIQUE SERIAL NUMBER */
		/******************************/
		serialNumber = AstNodeSerialNumber.getFresh();

		/***************************************/
		/* PRINT CORRESPONDING DERIVATION RULE */
		/***************************************/
		System.out.print("====================== exp -> exp BINOP exp\n");

		/*******************************/
		/* COPY INPUT DATA MEMBERS ... */
		/*******************************/
		this.left = left;
		this.right = right;
		this.op = op;
	}
	
	/*************************************************/
	/* The printing message for a binop exp AST node */
	/*************************************************/
	public void printMe()
	{
		String sop="";
		
		/*********************************/
		/* CONVERT op to a printable sop */
		/*********************************/
		if (op == PLUS)   {sop = "+";}
		if (op == MINUS)  {sop = "-";}
		if (op == TIMES)  {sop = "*";}
		if (op == DIVIDE) {sop = "/";}
		if (op == LT)     {sop = "<";}
		if (op == GT)     {sop = ">";}
		if (op == EQ)     {sop = "=";}
		if (op == AND)    {sop = "and";}
		if (op == OR)     {sop = "or";}
		
		/*************************************/
		/* AST NODE TYPE = AST BINOP EXP */
		/*************************************/
		System.out.print("AST NODE BINOP EXP\n");

		/**************************************/
		/* RECURSIVELY PRINT left + right ... */
		/**************************************/
		if (left != null) left.printMe();
		if (right != null) right.printMe();
		
		/***************************************/
		/* PRINT Node to AST GRAPHVIZ DOT file */
		/***************************************/
		AstGraphviz.getInstance().logNode(
				serialNumber,
			String.format("BINOP(%s)",sop));
		/****************************************/
		/* PRINT Edges to AST GRAPHVIZ DOT file */
		/****************************************/
		if (left  != null) AstGraphviz.getInstance().logEdge(serialNumber,left.serialNumber);
		if (right != null) AstGraphviz.getInstance().logEdge(serialNumber,right.serialNumber);
	}

	public Type semantMe() throws SemanticError
	{
		// semanting the left and right expressions
		Type leftType = left.semantMe();
		Type rightType = right.semantMe();
		
		// checking for null types
		if (leftType == null || rightType == null)
			throw new SemanticError(line);

		// int+int = int, string+string = string, otherwise error
		if (op == PLUS)
		{
			if (leftType == TypeInt.getInstance() && rightType == TypeInt.getInstance())
				return TypeInt.getInstance();
			if (leftType == TypeString.getInstance() && rightType == TypeString.getInstance())
				return TypeString.getInstance();
			else
				throw new SemanticError(line);
		}

		if (op == EQ)
		{
			if (Types.canCompare(leftType, rightType))
				return TypeInt.getInstance();
			else
				throw new SemanticError(line);
		}
		
		if (op == DIVIDE)
		{
			Integer constantDivisor = right.constantIntValue();
			if (constantDivisor != null && constantDivisor == 0)
				throw new SemanticError(line);
		}

		// for all other operations, both types must be int
		if (leftType != TypeInt.getInstance() || rightType != TypeInt.getInstance())
			throw new SemanticError(line);	
		return TypeInt.getInstance();
	}

	public Integer constantIntValue()
	{
		if (op == EQ)
		{
			Integer leftInteger = left.constantIntValue();
			Integer rightInteger = right.constantIntValue();
			if (leftInteger != null && rightInteger != null)
			{
				return leftInteger.equals(rightInteger) ? 1 : 0;
			}

			String leftString = left.constantStringValue();
			String rightString = right.constantStringValue();
			if (leftString != null && rightString != null)
			{
				return leftString.equals(rightString) ? 1 : 0;
			}
			return null;
		}

		Integer leftValue = left.constantIntValue();
		Integer rightValue = right.constantIntValue();
		if (leftValue == null || rightValue == null)
		{
			return null;
		}

		if (op == PLUS) return leftValue + rightValue;
		if (op == MINUS) return leftValue - rightValue;
		if (op == TIMES) return leftValue * rightValue;
		if (op == DIVIDE && rightValue != 0) return leftValue / rightValue;
		if (op == LT) return leftValue < rightValue ? 1 : 0;
		if (op == GT) return leftValue > rightValue ? 1 : 0;
		if (op == AND) return leftValue != 0 && rightValue != 0 ? 1 : 0;
		if (op == OR) return leftValue != 0 || rightValue != 0 ? 1 : 0;
		return null;
	}

	public String constantStringValue()
	{
		if (op != PLUS)
		{
			return null;
		}
		String leftValue = left.constantStringValue();
		String rightValue = right.constantStringValue();
		if (leftValue == null || rightValue == null)
		{
			return null;
		}
		return leftValue + rightValue;
	}
}
