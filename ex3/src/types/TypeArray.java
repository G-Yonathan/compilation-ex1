package types;

public class TypeArray extends Type {
    public Type elementType;

    /* Constructor */
    public TypeArray(String name, Type elementType) {
        this.name = name;
        this.elementType = elementType;
    }

    public boolean isArray() {
        return true;
    }
}
