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

	/* Add a member to the class */
	public void addMember(TypeClassVarDec member) {
		// create a new node for the member
		TypeClassVarDecList node = new TypeClassVarDecList(member, null);
		
		// this is the first member being added
		if (members == null) { 
			members = node;
		} else {
			TypeClassVarDecList currentMembers = members;
			while (currentMembers.tail != null) {
				currentMembers = currentMembers.tail;
			}
			// append the new member to the end of the list
			currentMembers.tail = node; 
		}

	}

	/* Find a member by name in the class and its ancestors */
	public TypeClassVarDec findMember(String name) {
		// goes over the class and its ancestors
		for (TypeClass curr_class = this; curr_class != null ; curr_class = curr_class.father) {
			// search for the member in the current class
			for (TypeClassVarDecList memberList = curr_class.members; memberList != null; memberList = memberList.tail) {
				if (memberList.head.name.equals(name)) {
					return memberList.head;
				}
			}
		}
		return null;
	}

	/* Check if this class is a subclass of another */
	public boolean isSubclassOf(TypeClass other) {
		for (TypeClass curr_class = this; curr_class != null ; curr_class = curr_class.father) {
			if (curr_class == other) {
				return true;
			}
		}
		return false;
	}
}
