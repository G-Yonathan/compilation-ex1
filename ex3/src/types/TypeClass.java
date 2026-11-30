package types;

public class TypeClass extends Type
{
	/*********************************************************************/
	/* If this class does not extend a father class this should be null  */
	/*********************************************************************/
	public TypeClass father;

	/**************************************************/
	/* Gather up all data members in one place        */
	/* Note that data members coming from the AST are */
	/* packed together with the class methods         */
	/**************************************************/
	public TypeClassVarDecList members;

	/* Constructor */
	public TypeClass(TypeClass father, String name, TypeClassVarDecList members)
	{
		this.name = name;
		this.father = father;
		this.members = members;
	}

	public boolean isClass() {
		return true;
	}

	public void addMember(TypeClassVarDec member) {
		/* TODO: Implementation for adding a member to the class */
	}

	public TypeClassVarDec findMember(String name) {
		/* TODO: Implementation for finding a member in the class */
		return null;
	}

	public boolean isSubclassOf(TypeClass other) {
		/* TODO: Implementation for checking if this class is a subclass of another */
		return false;
	}
}
