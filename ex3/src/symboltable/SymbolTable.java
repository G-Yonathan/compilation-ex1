/* PACKAGE */
package symboltable;

/* GENERAL IMPORTS */
import java.io.PrintWriter;

/* PROJECT IMPORTS */
import types.*;

/* SYMBOL TABLE */
public class SymbolTable
{
	private int hashArraySize = 10;
	
	/* The actual symbol table data structure */
	private SymbolTableEntry[] table = new SymbolTableEntry[hashArraySize];
	private SymbolTableEntry top;
	private int topIndex = 0;
	private int scopeDepth = 0; // 0 = global scope, 1 = first nested scope, etc.
	private TypeFunction currentFunction = null;
	private TypeClass currentClass = null;
	private static final String SCOPE_BOUNDARY = "SCOPE-BOUNDARY";
	
	/* A very primitive hash function for exposition purposes */
	private int hash(String s)
	{
		if (s.charAt(0) == 'l') {return 1;}
		if (s.charAt(0) == 'm') {return 2;}
		if (s.charAt(0) == 'r') {return 3;}
		if (s.charAt(0) == 'i') {return 4;}
		if (s.charAt(0) == 'd') {return 5;}
		if (s.charAt(0) == 'k') {return 6;}
		if (s.charAt(0) == 'f') {return 7;}
		if (s.charAt(0) == 'S') {return 8;}
		return 9;
	}

	
	/****************************************************************************/
	/* Enter a variable, function, class type or array type to the symbol table */
	/****************************************************************************/
	public void enter(String name, Type type, SymbolKind kind)
	{
		/*************************************************/
		/* [1] Compute the hash value for this new entry */
		/*************************************************/
		int hashValue = hash(name);
		
		/******************************************************************************/
		/* [2] Extract what will eventually be the next entry in the hashed position  */
		/*     NOTE: this entry can very well be null, but the behaviour is identical */
		/******************************************************************************/
		SymbolTableEntry next = table[hashValue];
	
		/**************************************************************************/
		/* [3] Prepare a new symbol table entry with name, type, next and prevtop */
		/**************************************************************************/
		SymbolTableEntry e = new SymbolTableEntry(name, type, kind, scopeDepth, hashValue, next, top, topIndex++);
		
		/**********************************************/
		/* [4] Update the top of the symbol table ... */
		/**********************************************/
		top = e;
		
		/****************************************/
		/* [5] Enter the new entry to the table */
		/****************************************/
		table[hashValue] = e;
		
		/**************************/
		/* [6] Print Symbol Table */
		/**************************/
		printMe();
	}

	public SymbolTableEntry findEntry(String name) 
	{
		int hashValue = hash(name);

		// Active local and class scopes are searched from innermost to outermost.
		for (SymbolTableEntry entry = top; entry != null; entry = entry.prevtop)
		{
			if (entry.kind != null && entry.scopeDepth > 0 && name.equals(entry.name))
			{
				return entry;
			}
		}

		// Inherited members take precedence over globals inside a class.
		if (currentClass != null)
		{
			TypeClassVarDec member = currentClass.findMember(name);
			if (member != null)
			{
				SymbolKind kind = member.t instanceof TypeFunction ? SymbolKind.FUNC : SymbolKind.VAR;
				return new SymbolTableEntry(name, member.t, kind, 0, hashValue, null, null, -1);
			}
		}

		// Global declarations are last in the lookup order.
		for (SymbolTableEntry entry = table[hashValue]; entry != null; entry = entry.next)
		{
			if (entry.scopeDepth == 0 && name.equals(entry.name))
			{
				return entry;
			}
		}
		return null;
	}

	public SymbolTableEntry findInCurrentScope(String name)
	{
		for (SymbolTableEntry entry = top; entry != null; entry = entry.prevtop)
		{
			if (entry.kind == null && SCOPE_BOUNDARY.equals(entry.name))
			{
				break;
			}
			if (entry.scopeDepth == scopeDepth && name.equals(entry.name))
			{
				return entry;
			}
		}
		return null;
	}

	/***************************************************************************/
	/* begine scope = Enter the <SCOPE-BOUNDARY> element to the data structure */
	/***************************************************************************/
	public void beginScope()
	{
		/************************************************************************/
		/* Though <SCOPE-BOUNDARY> entries are present inside the symbol table, */
		/* they are not really types. In order to be able to debug print them,  */
		/* a special TYPE_FOR_SCOPE_BOUNDARIES was developed for them. This     */
		/* class only contain their type name which is the bottom sign: _|_     */
		/************************************************************************/
		enter(
			SCOPE_BOUNDARY,
			new TypeForScopeBoundaries("NONE"),
			null
		);
		scopeDepth++;
	}

	/********************************************************************************/
	/* end scope = Keep popping elements out of the data structure,                 */
	/* from most recent element entered, until a <NEW-SCOPE> element is encountered */
	/********************************************************************************/
	public void endScope()
	{
		/**************************************************************************/
		/* Pop elements from the symbol table stack until a SCOPE-BOUNDARY is hit */		
		/**************************************************************************/
		while (top != null && !SCOPE_BOUNDARY.equals(top.name))
		{
			table[top.index] = top.next;
			topIndex = topIndex -1;
			top = top.prevtop;
		}
		if (top == null)
		{
			return;
		}
		/**************************************/
		/* Pop the SCOPE-BOUNDARY sign itself */		
		/**************************************/
		table[top.index] = top.next;
		topIndex = topIndex -1;
		top = top.prevtop;
		scopeDepth--;
	}
	
	/* Check if the current scope is the global scope */
	public boolean isGlobalScope()
	{
		return (scopeDepth == 0);
	}

	/* Setters and getters for the current function and class */
	public void setCurrentFunction(TypeFunction func)
	{
		this.currentFunction = func;
	}

	public void setCurrentClass(TypeClass cls)
	{
		this.currentClass = cls;
	}

	public TypeFunction getCurrentFunction()
	{
		return this.currentFunction;
	}

	public TypeClass getCurrentClass()
	{
		return this.currentClass;
	}

	public static int n=0;
	
	public void printMe()
	{
		int i=0;
		int j=0;
		String dirname="./output/";
		String filename=String.format("SYMBOL_TABLE_%d_IN_GRAPHVIZ_DOT_FORMAT.txt",n++);

		try
		{
			/*******************************************/
			/* [1] Open Graphviz text file for writing */
			/*******************************************/
			PrintWriter fileWriter = new PrintWriter(dirname+filename);

			/*********************************/
			/* [2] Write Graphviz dot prolog */
			/*********************************/
			fileWriter.print("digraph structs {\n");
			fileWriter.print("rankdir = LR\n");
			fileWriter.print("node [shape=record];\n");

			/*******************************/
			/* [3] Write Hash Table Itself */
			/*******************************/
			fileWriter.print("hashTable [label=\"");
			for (i=0;i<hashArraySize-1;i++) { fileWriter.format("<f%d>\n%d\n|",i,i); }
			fileWriter.format("<f%d>\n%d\n\"];\n",hashArraySize-1,hashArraySize-1);
		
			/****************************************************************************/
			/* [4] Loop over hash table array and print all linked lists per array cell */
			/****************************************************************************/
			for (i=0;i<hashArraySize;i++)
			{
				if (table[i] != null)
				{
					/*****************************************************/
					/* [4a] Print hash table array[i] -> entry(i,0) edge */
					/*****************************************************/
					fileWriter.format("hashTable:f%d -> node_%d_0:f0;\n",i,i);
				}
				j=0;
				for (SymbolTableEntry it = table[i]; it!=null; it=it.next)
				{
					/*******************************/
					/* [4b] Print entry(i,it) node */
					/*******************************/
					fileWriter.format("node_%d_%d ",i,j);
					fileWriter.format("[label=\"<f0>%s|<f1>%s|<f2>prevtop=%d|<f3>next\"];\n",
						it.name,
						it.type.name,
						it.prevtopIndex);

					if (it.next != null)
					{
						/***************************************************/
						/* [4c] Print entry(i,it) -> entry(i,it.next) edge */
						/***************************************************/
						fileWriter.format(
							"node_%d_%d -> node_%d_%d [style=invis,weight=10];\n",
							i,j,i,j+1);
						fileWriter.format(
							"node_%d_%d:f3 -> node_%d_%d:f0;\n",
							i,j,i,j+1);
					}
					j++;
				}
			}
			fileWriter.print("}\n");
			fileWriter.close();
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}		
	}
	
	/**************************************/
	/* USUAL SINGLETON IMPLEMENTATION ... */
	/**************************************/
	private static SymbolTable instance = null;

	/*****************************/
	/* PREVENT INSTANTIATION ... */
	/*****************************/
	protected SymbolTable() {}

	/******************************/
	/* GET SINGLETON INSTANCE ... */
	/******************************/
	public static SymbolTable getInstance()
	{
		if (instance == null)
		{
			/*******************************/
			/* [0] The instance itself ... */
			/*******************************/
			instance = new SymbolTable();

			/*****************************************/
			/* [1] Enter primitive types int, string */
			/*****************************************/
			instance.enter("int",   TypeInt.getInstance(), SymbolKind.TYPE);
			instance.enter("string", TypeString.getInstance(), SymbolKind.TYPE);
			instance.enter("void", TypeVoid.getInstance(), SymbolKind.TYPE);

			/***************************************/
			/* [3] Enter library function PrintInt */
			/***************************************/
			instance.enter(
				"PrintInt",
				new TypeFunction(
					TypeVoid.getInstance(),
					"PrintInt",
					new TypeList(
						TypeInt.getInstance(),
						null)), 
				SymbolKind.FUNC);

			instance.enter(
				"PrintString",
				new TypeFunction(
					TypeVoid.getInstance(),
					"PrintString",
					new TypeList(
						TypeString.getInstance(),
						null)),
				SymbolKind.FUNC);
			
		}
		return instance;
	}
}
