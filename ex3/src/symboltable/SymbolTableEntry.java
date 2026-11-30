/* PACKAGE */
package symboltable;

/* PROJECT IMPORTS */
import types.*;

/* SYMBOL TABLE ENTRY */
public class SymbolTableEntry
{
	int index; 							// index
	public String name; 				// name
	public Type type; 					// TYPE value
	public SymbolKind kind; 			// kind
	public int scopeDepth; 				// scope
	public SymbolTableEntry prevtop; 	// prevtop symbol table entry
	public SymbolTableEntry next; 		// next symbol table entry
	public int prevtopIndex;			// for debug purposes
	
	/******************/
	/* CONSTRUCTOR(S) */
	/******************/
	public SymbolTableEntry(
		String name,
		Type type,
		SymbolKind kind,
		int scopeDepth,
		int index,
		SymbolTableEntry next,
		SymbolTableEntry prevtop,
		int prevtopIndex)
	{
		this.index = index;
		this.name = name;
		this.type = type;
		this.kind = kind;
		this.scopeDepth = scopeDepth;
		this.next = next;
		this.prevtop = prevtop;
		this.prevtopIndex = prevtopIndex;
	}
}
