package types;

public class TypeVoid extends Type
{
	private static TypeVoid instance = null;
	protected TypeVoid() {}

	/* get singleton instance */
	public static TypeVoid getInstance()
	{
		if (instance == null)
		{
			instance = new TypeVoid();
			instance.name = "void";
		}
		return instance;
	}
}
