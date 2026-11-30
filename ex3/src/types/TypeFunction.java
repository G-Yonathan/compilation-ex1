package types;

public class TypeFunction extends Type
{
	
	public Type returnType; // return type of the function
	public TypeList params; // types of input params
	
	/* Constructor */
	public TypeFunction(Type returnType, String name, TypeList params)
	{
		this.name = name;
		this.returnType = returnType;
		this.params = params;
	}

	public boolean sameSignature(TypeFunction other) {
		if (this.returnType != other.returnType) {
			return false;
		}
		/* compare the parameter types one by one, in order */
		TypeList a = this.params;
		TypeList b = other.params;
		while (a != null && b != null) {
			if (a.head != b.head) {
				return false;
			}
			a = a.tail;
			b = b.tail;
		}
		/* same signature only if both lists ended together (same length) */
		return (a == null && b == null);
	}
}
