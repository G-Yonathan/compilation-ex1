#!/usr/bin/env bash
set -u

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
JAR_PATH="$ROOT_DIR/SEMANT"

if [[ ! -f "$JAR_PATH" ]]; then
	echo "SEMANT not found; build first with make from ex3/"
	exit 1
fi

to_java_path() {
	if command -v cygpath >/dev/null 2>&1; then
		cygpath -m "$1"
	else
		printf '%s' "$1"
	fi
}

TEMP_DIR="$(mktemp -d)"
trap 'rm -rf "$TEMP_DIR"' EXIT
mkdir -p "$TEMP_DIR/output"
JAVA_JAR_PATH="$(to_java_path "$JAR_PATH")"
PASSED=0
FAILED=0

run_case() {
	local name="$1"
	local expected="$2"
	local program="$3"
	local input_path="$TEMP_DIR/$name.l"
	local output_path="$TEMP_DIR/$name.out"
	local actual

	printf '%s\n' "$program" > "$input_path"
	(
		cd "$TEMP_DIR" || exit 1
		java -jar "$JAVA_JAR_PATH" "$(to_java_path "$input_path")" "$(to_java_path "$output_path")" >/dev/null 2>&1
	)
	actual="$(tr -d '\r\n' < "$output_path" 2>/dev/null || printf '<no output>')"
	if [[ "$actual" == "$expected" ]]; then
		printf 'PASS %s\n' "$name"
		PASSED=$((PASSED + 1))
	else
		printf 'FAIL %s: expected %s, got %s\n' "$name" "$expected" "$actual"
		FAILED=$((FAILED + 1))
	fi
}

# Valid programs
run_case valid_primitives OK 'void main() { int n := 1; string s := "ok"; }'
run_case valid_string_concat OK 'void main() { PrintString("a" + "b"); }'
run_case valid_array_allocation_and_access OK 'array IntArray = int[]; void main() { IntArray a := new int[2]; a[0] := 7; }'
run_case valid_nested_array OK 'array IntArray = int[]; array Matrix = IntArray[]; void main() { Matrix m := new IntArray[3]; }'
run_case valid_subclass_assignment OK 'class Animal { int age; } class Dog extends Animal { int bark; } void main() { Animal pet := new Dog; }'
run_case valid_inherited_field OK 'class Animal { int age; } class Dog extends Animal { int bark; } void main() { Dog d := new Dog; d.age := 4; }'
run_case valid_inherited_method OK 'class Animal { int sound() { return 1; } } class Dog extends Animal { int bark; } void main() { Dog d := new Dog; int n := d.sound(); }'
run_case valid_exact_override OK 'class Animal { int sound(int x) { return x; } } class Dog extends Animal { int sound(int x) { return x + 1; } } void main() { Dog d := new Dog; int n := d.sound(2); }'
run_case valid_recursion OK 'int count(int n) { if (n = 0) { return 0; } return count(n - 1); } void main() { int n := count(2); }'
run_case valid_library_functions OK 'void main() { PrintInt(2); PrintString("hello"); }'
run_case valid_separate_if_else_scopes OK 'void main() { if (1) { int x; } else { int x; } }'
run_case valid_nested_shadowing OK 'int x; void main() { if (1) { int x; } x := 2; }'
run_case valid_nil_class_assignment OK 'class Animal { int age; } void main() { Animal a := nil; if (a = nil) { PrintInt(1); } }'
run_case valid_nil_array_comparison OK 'array IntArray = int[]; void main() { IntArray a; if (a = nil) { PrintInt(1); } }'
run_case valid_same_array_assignment OK 'array IntArray = int[]; void main() { IntArray a := new int[2]; IntArray b := a; }'
run_case valid_self_referential_class OK 'class Node { Node next; } void main() { Node n := new Node; }'
run_case valid_subclass_equality OK 'class Animal { int age; } class Dog extends Animal { int bark; } void main() { Animal a := new Animal; Dog d := new Dog; if (a = d) { PrintInt(1); } }'
run_case valid_nonvoid_path_without_return OK 'int maybe(int x) { if (x = 0) { return 1; } PrintInt(x); } void main() { int n := maybe(2); }'
run_case valid_local_redeclaration_after_scope OK 'void main() { if (1) { int x; } int x; }'
run_case valid_subclass_return OK 'class Animal { int age; } class Dog extends Animal { int bark; } Animal make() { Dog d := new Dog; return d; } void main() { Animal a := make(); }'
run_case valid_same_array_alias_comparison OK 'array Numbers = int[]; void main() { Numbers a := new int[2]; Numbers b := nil; if (a = b) { PrintInt(1); } }'
run_case valid_compound_constant_expressions OK 'array Numbers = int[]; void main() { Numbers a := new int[1 + 2]; a[1 + 1] := 4; PrintInt(8 / (1 + 1)); }'
run_case valid_while_scope OK 'int x; void main() { while (x < 2) { int x; x := 1; } x := 3; }'
run_case valid_subclass_argument OK 'class Animal { int age; } class Dog extends Animal { int bark; } void take(Animal a) { PrintInt(a.age); } void main() { Dog d := new Dog; take(d); }'
run_case valid_global_fallback_inside_method OK 'int globalValue; class A { int field; int getGlobal() { return globalValue; } } void main() { A a := new A; int n := a.getGlobal(); }'
run_case valid_unqualified_inherited_field OK 'class A { int value; } class B extends A { int get() { return value; } } void main() { B b := new B; int n := b.get(); }'
run_case valid_member_initializer_uses_earlier_field OK 'class A { int first; int second := first; } void main() { A a := new A; }'
run_case valid_string_equality OK 'void main() { if ("a" = "a") { PrintInt(1); } }'
run_case valid_integer_logical_operators OK 'void main() { if (1 and 2 or 0) { PrintInt(1); } }'
run_case valid_parameter_shadows_global OK 'int value; void f(int value) { PrintInt(value); } void main() { f(2); }'
run_case valid_class_field_shadows_global OK 'int value; class A { string value; string get() { return value; } } void main() { A a := new A; PrintString(a.get()); }'

# Invalid programs
run_case error_undefined_variable 'ERROR(1)' 'void main() { x := 1; }'
run_case error_duplicate_local 'ERROR(1)' 'void main() { int x; int x; }'
run_case error_void_local 'ERROR(1)' 'void main() { void x; }'
run_case error_void_parameter 'ERROR(1)' 'void f(void x) { return; } void main() { PrintInt(1); }'
run_case error_unknown_type 'ERROR(1)' 'void main() { Missing x; }'
run_case error_primitive_initializer_type 'ERROR(1)' 'void main() { int x := "bad"; }'
run_case error_base_to_subclass_assignment 'ERROR(1)' 'class Animal { int age; } class Dog extends Animal { int bark; } void main() { Dog d := new Animal; }'
run_case error_duplicate_array_type 'ERROR(1)' 'array Numbers = int[]; array Numbers = string[];'
run_case error_forward_array_element_type 'ERROR(1)' 'array Numbers = Later[]; array Later = int[];'
run_case error_unknown_parent 'ERROR(1)' 'class Dog extends Missing { int bark; }'
run_case error_array_as_parent 'ERROR(1)' 'array Animal = int[]; class Dog extends Animal { int bark; }'
run_case error_duplicate_class_field 'ERROR(1)' 'class A { int x; int x; } void main() { PrintInt(1); }'
run_case error_inherited_field_shadow 'ERROR(1)' 'class A { int x; } class B extends A { int x; } void main() { PrintInt(1); }'
run_case error_overload_instead_of_exact_override 'ERROR(1)' 'class A { int f(int x) { return x; } } class B extends A { int f(string x) { return 1; } } void main() { PrintInt(1); }'
run_case error_method_shadows_inherited_field 'ERROR(1)' 'class A { int f; } class B extends A { int f() { return 1; } } void main() { PrintInt(1); }'
run_case error_reference_to_later_member 'ERROR(1)' 'class A { int f() { return x; } int x; } void main() { PrintInt(1); }'
run_case error_unknown_function 'ERROR(1)' 'void main() { missing(); }'
run_case error_call_before_declaration 'ERROR(1)' 'void main() { later(); } void later() { PrintInt(1); }'
run_case error_wrong_argument_count 'ERROR(1)' 'int f(int x) { return x; } void main() { f(); }'
run_case error_wrong_argument_type 'ERROR(1)' 'int f(int x) { return x; } void main() { f("bad"); }'
run_case error_missing_return_value 'ERROR(1)' 'int f() { return; } void main() { PrintInt(1); }'
run_case error_wrong_return_type 'ERROR(1)' 'int f() { return "bad"; } void main() { PrintInt(1); }'
run_case error_value_returned_from_void 'ERROR(1)' 'void f() { return 1; } void main() { PrintInt(1); }'
run_case error_nonint_if_condition 'ERROR(1)' 'void main() { if ("bad") { PrintInt(1); } }'
run_case error_method_used_as_field 'ERROR(1)' 'class A { int f() { return 1; } } void main() { A a := new A; int x := a.f; }'
run_case error_field_called_as_method 'ERROR(1)' 'class A { int x; } void main() { A a := new A; a.x(); }'
run_case error_nonint_array_index 'ERROR(1)' 'array IntArray = int[]; void main() { IntArray a := new int[2]; PrintInt(a["x"]); }'
run_case error_negative_array_index 'ERROR(1)' 'array IntArray = int[]; void main() { IntArray a := new int[2]; PrintInt(a[-1]); }'
run_case error_zero_array_size 'ERROR(1)' 'array IntArray = int[]; void main() { IntArray a := new int[0]; }'
run_case error_division_by_literal_zero 'ERROR(1)' 'void main() { PrintInt(1 / 0); }'
run_case error_incomparable_equality 'ERROR(1)' 'void main() { if (1 = "x") { PrintInt(1); } }'
run_case error_string_subtraction 'ERROR(1)' 'void main() { string s := "a" - "b"; }'
run_case error_parameter_redeclared_in_body 'ERROR(1)' 'void f(int x) { int x; } void main() { PrintInt(1); }'
run_case error_duplicate_parameters 'ERROR(1)' 'void f(int x, int x) { PrintInt(1); } void main() { PrintInt(1); }'
run_case error_void_array_element 'ERROR(1)' 'array Bad = void[];'
run_case error_global_var_function_name_collision 'ERROR(1)' 'int same; void same() { PrintInt(1); }'
run_case error_forward_class_type 'ERROR(1)' 'class A { B b; } class B { int x; }'
run_case error_distinct_array_alias_assignment 'ERROR(1)' 'array First = int[]; array Second = int[]; void main() { First a := new int[2]; Second b := a; }'
run_case error_distinct_array_alias_equality 'ERROR(1)' 'array First = int[]; array Second = int[]; void main() { First a; Second b; if (a = b) { PrintInt(1); } }'
run_case error_array_subclass_substitution 'ERROR(1)' 'class Animal { int age; } class Dog extends Animal { int bark; } array Animals = Animal[]; void main() { Animals a := new Dog[2]; }'
run_case error_new_nonclass_as_object 'ERROR(1)' 'void main() { int x := new int; }'
run_case error_array_new_requires_brackets 'ERROR(1)' 'array Numbers = int[]; void main() { Numbers a := new Numbers; }'
run_case error_array_element_result_type 'ERROR(1)' 'array Numbers = int[]; void main() { Numbers a := new int[1]; string s := a[0]; }'
run_case error_nil_to_int 'ERROR(1)' 'void main() { int x := nil; }'
run_case error_nil_to_string 'ERROR(1)' 'void main() { string s := nil; }'
run_case error_nil_compared_to_int 'ERROR(1)' 'void main() { if (nil = 1) { PrintInt(1); } }'
run_case error_unrelated_class_equality 'ERROR(1)' 'class A { int a; } class B { int b; } void main() { A a := new A; B b := new B; if (a = b) { PrintInt(1); } }'
run_case error_void_class_field 'ERROR(1)' 'class A { void field; }'
run_case error_void_global_variable 'ERROR(1)' 'void value;'
run_case error_subclass_parameter_override 'ERROR(1)' 'class Animal { int f(Animal a) { return 1; } } class Dog extends Animal { int f(Dog d) { return 1; } } void main() { PrintInt(1); }'
run_case error_override_return_type 'ERROR(1)' 'class A { int f() { return 1; } } class B extends A { string f() { return "x"; } } void main() { PrintInt(1); }'
run_case error_override_parameter_order 'ERROR(1)' 'class A { int f(int x, string y) { return x; } } class B extends A { int f(string y, int x) { return x; } } void main() { PrintInt(1); }'
run_case error_field_shadows_inherited_method 'ERROR(1)' 'class A { int f() { return 1; } } class B extends A { int f; }'
run_case error_method_collides_with_own_field 'ERROR(1)' 'class A { int f; int f() { return 1; } }'
run_case error_same_class_method_overload 'ERROR(1)' 'class A { int f(int x) { return x; } int f(string x) { return 1; } }'
run_case error_redeclare_library_function 'ERROR(1)' 'void PrintInt() { PrintInt(1); }'
run_case error_type_and_variable_share_namespace 'ERROR(1)' 'array Numbers = int[]; int Numbers;'
run_case error_class_and_variable_share_namespace 'ERROR(1)' 'class A { int x; } int A;'
run_case error_method_references_later_method 'ERROR(1)' 'class A { int first() { return later(); } int later() { return 1; } }'
run_case error_while_condition 'ERROR(1)' 'void main() { while ("bad") { PrintInt(1); } }'
run_case error_if_local_escapes_scope 'ERROR(1)' 'void main() { if (1) { int hidden; } hidden := 1; }'
run_case error_while_local_escapes_scope 'ERROR(1)' 'void main() { while (0) { int hidden; } hidden := 1; }'
run_case error_negative_compound_allocation_size 'ERROR(1)' 'array Numbers = int[]; void main() { Numbers a := new int[1 - 2]; }'
run_case error_string_logical_operand 'ERROR(1)' 'void main() { if ("x" and 1) { PrintInt(1); } }'
run_case error_mixed_string_addition 'ERROR(1)' 'void main() { string s := "x" + 1; }'
run_case error_reserved_keyword_identifier 'ERROR(1)' 'void main() { int int; }'
run_case error_library_function_signature 'ERROR(1)' 'void main() { PrintInt("wrong"); }'

# Output-format checks that use multiple source lines or malformed input.
run_case error_semantic_line_three 'ERROR(3)' 'void main() {
int x;
x := "bad";
}'
run_case error_first_semantic_error_line 'ERROR(2)' 'void main() {
int x := "bad";
int y := nil;
}'
run_case error_syntax_line_three 'ERROR(3)' 'void main() {
PrintInt(1)
}'
run_case error_lexical_format ERROR 'void main() { PrintInt(1); }
@'

# Regression cases for constant arithmetic in sizes, indices, and divisors.
run_case constant_zero_array_size 'ERROR(1)' 'array IntArray = int[]; void main() { IntArray a := new int[1 - 1]; }'
run_case constant_negative_index 'ERROR(1)' 'array IntArray = int[]; void main() { IntArray a := new int[2]; PrintInt(a[1 - 2]); }'
run_case constant_zero_divisor 'ERROR(1)' 'void main() { PrintInt(1 / (1 - 1)); }'
run_case constant_string_comparison_zero_size 'ERROR(1)' 'array IntArray = int[]; void main() { IntArray a := new int["a" = "b"]; }'
run_case constant_string_concatenation_comparison_positive_size OK 'array IntArray = int[]; void main() { IntArray a := new int["a" + "b" = "ab"]; }'
run_case constant_string_comparison_zero_divisor 'ERROR(1)' 'void main() { PrintInt(1 / ("a" = "b")); }'

printf '\nPassed: %d, Failed: %d\n' "$PASSED" "$FAILED"
[[ "$FAILED" -eq 0 ]]