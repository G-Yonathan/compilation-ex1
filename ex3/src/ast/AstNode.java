package ast;

import types.*;

public abstract class AstNode
{
	/*******************************************/
	/* The serial number is for debug purposes */
	/* In particular, it can help in creating  */
	/* a graphviz dot format of the AST ...    */
	/*******************************************/
	public int serialNumber;
	
	/**************************************************/
	/* 1-based line in the source file where this     */
	/* construct starts (needed for semantic errors)  */
	/**************************************************/
	public int line;
	
	
	/***********************************************/
	/* The default message for an unknown AST node */
	/***********************************************/
	public void printMe()
	{
		System.out.print("AST NODE UNKNOWN\n");
	}
	
	public Type semantMe() throws SemanticError
	{
		return null;
	}
}
