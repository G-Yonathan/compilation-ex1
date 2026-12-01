package types;

/* Utility class for type checking operations */
public class Types {

    /* Check if a value of type 'source' can be assigned to a variable of type 'target' */
    public static boolean canAssign(Type target, Type source){
        if (target == null || source == null) {
            return false;
        }
        // int x := 7;
        if (target == TypeInt.getInstance()) {
            if (source == TypeInt.getInstance()) {
                return true;
            }
            return false;
        }
        // string s := "hello";
        if (target == TypeString.getInstance()) {
            if (source == TypeString.getInstance()) {
                return true;
            }
            return false;
        }
        // Point p := nil; IntArray a := nil;
        if (source == TypeNil.getInstance()) {
            return target.isClass() || target.isArray();
        }
        if (target.isClass()) {
            if (!source.isClass()) {
                return false;
            }
            return ((TypeClass) source).isSubclassOf((TypeClass) target);
        }
        if (target.isArray()) {
            // same named array types
            if (source == target) {
                return true;
            }
            if (source.isArray() && source.name == null) { // anonymous array type: new T[n]
                return ((TypeArray) source).elementType == ((TypeArray) target).elementType;
            }
        }
        return false;
    }

    /* Check if two types can be compared using equality operators */
    public static boolean canCompare(Type left, Type right){
        if (left == null || right == null) {
            return false;
        }
        if (left == TypeNil.getInstance()) {
            return right.isClass() || right.isArray();
        }
        if (right == TypeNil.getInstance()) {
            return left.isClass() || left.isArray();
        }
        if (left.isClass() && right.isClass()) {
            return ((TypeClass) left).isSubclassOf((TypeClass) right) || ((TypeClass) right).isSubclassOf((TypeClass) left);
        }
        if (left.isArray() && right.isArray()) {
            return left == right;
        }
        if ((left == TypeInt.getInstance() || left == TypeString.getInstance()) && left == right) {
            return true;
        }
        return false;
    }
}
