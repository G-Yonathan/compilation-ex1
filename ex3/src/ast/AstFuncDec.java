package ast;
import symboltable.SymbolKind;
import symboltable.SymbolTable;
import types.Type;
import types.TypeClass;
import types.TypeClassVarDec;
import types.TypeFunction;
import types.TypeList;
import types.TypeVoid;

public class AstFuncDec extends AstDec
{
	/*****************************************************/
	/*  returnType ID ( [paramList] ) { stmtList }       */
	/*****************************************************/
	public AstType returnType;
	public String id;
	public AstParamList params;
	public AstStmtList body;

	/******************/
	/* CONSTRUCTOR(S) */
	/******************/
	public AstFuncDec(AstType returnType, String id, AstParamList params, AstStmtList body)
	{
		/******************************/
		/* SET A UNIQUE SERIAL NUMBER */
		/******************************/
		serialNumber = AstNodeSerialNumber.getFresh();

		/***************************************/
		/* PRINT CORRESPONDING DERIVATION RULE */
		/***************************************/
		if (params == null)
			System.out.format("====================== funcDec -> type ID( %s ) LPAREN RPAREN LBRACE stmtList RBRACE\n", id);
		else
			System.out.format("====================== funcDec -> type ID( %s ) LPAREN paramList RPAREN LBRACE stmtList RBRACE\n", id);

		/*******************************/
		/* COPY INPUT DATA MEMBERS ... */
		/*******************************/
		this.returnType = returnType;
		this.id = id;
		this.params = params;
		this.body = body;
		if (returnType != null) this.line = returnType.line;
	}

	/************************************************************/
	/* The printing message for a function declaration AST node */
	/************************************************************/
	public void printMe()
	{
		/********************************/
		/* AST NODE TYPE = AST FUNC DEC */
		/********************************/
		System.out.format("AST NODE FUNC DEC( %s )\n", id);

		/**************************************************/
		/* RECURSIVELY PRINT returnType + params + body   */
		/**************************************************/
		if (returnType != null) returnType.printMe();
		if (params     != null) params.printMe();
		if (body       != null) body.printMe();

		/***************************************/
		/* PRINT Node to AST GRAPHVIZ DOT file */
		/***************************************/
		AstGraphviz.getInstance().logNode(serialNumber, String.format("FUNC DEC\n%s(...)", id));

		/****************************************/
		/* PRINT Edges to AST GRAPHVIZ DOT file */
		/****************************************/
		if (returnType != null) AstGraphviz.getInstance().logEdge(serialNumber,returnType.serialNumber);
		if (params     != null) AstGraphviz.getInstance().logEdge(serialNumber,params.serialNumber);
		if (body       != null) AstGraphviz.getInstance().logEdge(serialNumber,body.serialNumber);
	}

	public Type semantMe() throws SemanticError
	{
		// Function already declared in the current scope
		SymbolTable symbolTable = SymbolTable.getInstance();
		if (symbolTable.findInCurrentScope(id) != null)
		{
			throw new SemanticError(line);
		}

		Type resultType = returnType.semantMe();
		TypeList parameterTypes = null;
		TypeList lastParameterType = null;
		for (AstParamList parameter = params; parameter != null; parameter = parameter.tail)
		{
			Type parameterType = parameter.type.semantMe();
			// Can't feed a function with void parameters or parameters that are not declared
			if (parameterType == null || parameterType == TypeVoid.getInstance())
			{
				throw new SemanticError(parameter.line);
			}
			TypeList typeNode = new TypeList(parameterType, null);
			if (parameterTypes == null)
			{
				parameterTypes = typeNode;
			}
			else
			{
				lastParameterType.tail = typeNode;
			}
			lastParameterType = typeNode;
		}

		TypeFunction functionType = new TypeFunction(resultType, id, parameterTypes);
		TypeClass owner = symbolTable.getCurrentClass();
		if (owner != null && symbolTable.getCurrentFunction() == null && owner.father != null)
		{
			TypeClassVarDec inherited = owner.father.findMember(id);
			if (inherited != null
					&& (!(inherited.t instanceof TypeFunction)
						|| !functionType.sameSignature((TypeFunction) inherited.t)))
			{
				throw new SemanticError(line);
			}
		}

		symbolTable.enter(id, functionType, SymbolKind.FUNC);
		if (owner != null && symbolTable.getCurrentFunction() == null)
		{
			owner.addMember(new TypeClassVarDec(functionType, id));
		}

		TypeFunction previousFunction = symbolTable.getCurrentFunction();
		symbolTable.setCurrentFunction(functionType);
		symbolTable.beginScope();
		try
		{
			if (params != null) params.semantMe();
			if (body != null) body.semantMe();
		}
		finally
		{
			symbolTable.endScope();
			symbolTable.setCurrentFunction(previousFunction);
		}
		return null;
	}
}
