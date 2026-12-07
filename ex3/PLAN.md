# Ex3 – Semantic Analysis: Overview & Work Plan

Due **17/12/2026, 23:59**. Full rules: [ex3.pdf](ex3.pdf).

## 1. What the program does

```mermaid
flowchart LR
    IN["input.txt<br/>(L program)"] --> LEX["Lexer<br/>jflex/LEX_FILE.lex<br/>(ours, from ex1/ex2)"]
    LEX -->|tokens| PAR["Parser<br/>cup/CUP_FILE.cup<br/>(ours, from ex2)"]
    PAR -->|builds| AST["AST<br/>src/ast/*.java<br/>(ours, from ex2)"]
    AST -->|"ast.semantMe()"| SEM["Semantic analysis<br/>recursive semantMe() walk<br/>(NEW in ex3)"]
    SEM --> OUT["output.txt"]

    LEX -. lexical error .-> E1["ERROR"]
    PAR -. syntax error .-> E2["ERROR(line)"]
    SEM -. first semantic error .-> E3["ERROR(line)"]
    SEM -->|no errors| OK["OK"]

    E1 --> OUT
    E2 --> OUT
    E3 --> OUT
    OK --> OUT
```

Run as: `java -jar SEMANT input.txt output.txt` (built by `make` from `ex3/`).

## 2. How the semantic analysis works

`Main` calls `semantMe()` **once**, on the root. Every node checks its own rules,
calls `semantMe()` on its children, and returns its own `Type`. The first broken
rule throws `SemanticError(line)`, which travels back up to `Main`.

```mermaid
flowchart TD
    MAIN["Main.java<br/>calls ast.semantMe()<br/>writes OK / ERROR(line)"] --> PROG["AstProgram"]
    PROG --> DECS["Declarations<br/>AstClassDec · AstFuncDec<br/>AstVarDec* · AstArrayTypedef"]
    DECS --> STMTS["Statements<br/>AstStmtIf · AstStmtWhile · AstStmtAssign*<br/>AstStmtReturn · AstStmtCallExp · AstStmtVarDec"]
    STMTS --> EXPS["Expressions & variables<br/>AstExpBinop · AstCallExp · AstNewExp<br/>AstVarSimple · AstVarField · AstVarSubscript"]

    DECS <-->|"enter / find<br/>begin / end scope"| ST[("symboltable/<br/>SymbolTable")]
    STMTS <--> ST
    EXPS <--> ST

    DECS -->|"canAssign · canCompare<br/>findMember · isSubclassOf"| TY[("types/<br/>Type classes + helpers")]
    STMTS --> TY
    EXPS --> TY

    EXPS -. "SemanticError(line)" .-> MAIN
```

| Where | Role |
|---|---|
| `src/ast/*.java` | **All the rules.** One `semantMe()` per node. |
| `src/types/` | Type objects (`int`, `string`, `void`, class, array, nil) and shared checks (`canAssign`, `canCompare`, ...). |
| `src/symboltable/` | Scopes and name lookup (`enter`, `find`, `beginScope`, `endScope`). |
| `cup/CUP_FILE.cup` | No rules – only records `line` on every node. |
| `src/Main.java` | No rules – parse, call `semantMe()`, write the result. |

## 3. The rules, by area (PDF section)

| Area | Main rules |
|---|---|
| Types (2.1) | `void` only as a return type; class/array types must be defined earlier. |
| Classes (2.2) | Extend only earlier classes; members used only after definition; **no overloading**; overriding only with an identical signature; no member name reuse in the hierarchy; a subclass or `nil` is accepted where a class is expected. |
| Arrays (2.3) | Arrays are distinct **by name**; `new T[e]` needs `e` int (constant > 0); `a[e]` needs `e` int (constant ≥ 0). |
| Assignment (2.4) | Primitive types match exactly; class ← subclass; array ← same type or `new T[n]`; `nil` only into class/array. |
| Functions (2.5) | `if`/`while` condition is `int`; `return` matches the return type; calls check argument count and types; recursion allowed. |
| Operators (2.6) | `+` on int+int or string+string; other operators int only; constant division by 0 is an error; `=` needs comparable types. |
| Scopes (2.7) | One declaration per name per scope; single namespace for types, variables and functions; parameters share the function body's scope; inside a class: class → superclasses → global. |

---

## 4. Work plan – Itay & Adi

| | **Itay** | **Adi** |
|---|---|---|
| **Owns** | Everything that *declares* names: scopes, classes, functions | Everything that *uses* names: statements, expressions, types and assignment rules |
| **PDF sections** | 2.1, 2.2, 2.5 (returns), 2.7 (global / class / function scopes), 2.8 | 2.3, 2.4, 2.5 (conditions & calls), 2.6, 2.7 (block scopes) |

**Rule:** we never edit each other's files. Each of us works on our own branch and opens small PRs to `main`; the other one reviews.

### Already done

- [x] Our ex2 lexer, grammar and AST copied into `ex3/`
- [x] `Main.java`: `AstDecList` → `AstProgram`
- [x] `AstNode`: default `Type semantMe()` returning `null` (so every node compiles before it is implemented)
- [x] `types/TypeNil.java`
- [x] `AstExpInt.semantMe()` → `TypeInt`, `AstExpNil.semantMe()` → `TypeNil`

### Step 0 – Adi, before coding

| **Itay** | **Adi** – define the shared helper signatures |
|---|---|
| Reviews and approves Adi's signatures | - [x] `SemanticError(int line)` – checked exception (`extends Exception`); every `semantMe()` is declared `throws SemanticError` |
| | - [x] `SymbolTable`: `enter(name, type, kind)`, `findEntry(name)`, `findInCurrentScope(name)`, current function return type, current class |
| | - [x] `types`: `TypeArray(name, elementType)`, `TypeClass.findMember(name)`, `isSubclassOf(...)`, `canAssign(target, source)`, `canCompare(a, b)` |

Adi writes the exact names and parameters (as empty stubs) so both of us can code against them from day one. After Step 0, only the owner of a helper changes its signature.

### Step 1 – Foundation, in parallel (until ~2/12)

| **Itay** – symbol table & grammar | **Adi** – types, Main & tests |
|---|---|
| **`symboltable/`** | **`types/`** |
| - [ ] Entry kinds (TYPE / VAR / FUNC): `enter(name, type, kind)`, `findEntry(name)` | - [x] New `TypeArray(name, elementType)` with `isArray()` |
| - [ ] `findInCurrentScope(name)` | - [x] `TypeVoid` gets `name = "void"` |
| - [ ] Class-aware `find`: local scopes → class & superclasses → global | - [x] `TypeClass`: member list, `isClass()`, `findMember(name)`, `isSubclassOf(...)` |
| - [x] Current function return type and current class | - [x] `canAssign(target, source)` (PDF 2.4) |
| - [ ] Register `void` and `PrintString` at startup | - [x] `canCompare(a, b)` (PDF 2.6) |
| - [ ] `endScope`: fix `!=` → `.equals` | **`Main.java`** |
| - [ ] Turn off the debug printing (`printMe()` on every `enter`) | - [x] `new Parser(l, fileWriter)` |
| - [ ] Remove the old `find(name)` once `findEntry` works, so nobody calls it by mistake | |
| **`cup/CUP_FILE.cup`** | - [x] Lexical error → `ERROR`; `SemanticError` → `ERROR(line)`; otherwise `OK` |
| - [x] Set `line` on every node (statements, class members, params, expressions, `newExp`) – done by Adi `:)` It's OK you'll just do ex4+ex5 | - [x] Remove `printMe()` / Graphviz calls |
| | **Other** |
| | - [x] New `SemanticError` class (carries `line`) |
| | - [x] Script that runs the 20 tests and compares to `expected_output/` (`bash tests/run_tests.sh`) |

### Step 2 – AST nodes (~2/12 – 10/12)

| **Itay** – declarations, classes, functions (13 nodes) | **Adi** – statements, expressions, variables (17 nodes) |
|---|---|
| - [ ] `AstProgram` | **Batch 1 – no dependencies** |
| - [ ] `AstTypeInt`, `AstTypeString`, `AstTypeVoid`, `AstTypeId` | - [x] `AstExpInt`, `AstExpNil`, `AstExpString`, `AstExpVar`, `AstExpCallExp` |
| - [ ] `AstArrayTypedef` | - [x] `AstStmtList`, `AstStmtCallExp` |
| - [ ] `AstVarDecExp`, `AstVarDecNewExp` | - [x] `AstStmtIf`, `AstStmtWhile` |
| - [ ] `AstClassDec`, `AstCFieldList` (overriding, overloading, member shadowing) | - [x] `AstStmtAssign`, `AstStmtAssignNew` |
| - [ ] `AstFuncDec`, `AstParamList`, `AstStmtReturn` | - [x] `AstExpBinop` |
| | - [x] `AstVarField`, `AstVarSubscript` |
| | **Batch 2 – uses Itay's `AstType*`** |
| | - [x] `AstStmtVarDec`, `AstNewExp` |
| | **Batch 3 – uses Itay's `findEntry`** |
| | - [x] `AstVarSimple` |
| | - [x] `AstCallExp` |
| | (`AstExpList` needs no `semantMe()` – `AstCallExp` walks it) |

Why this split:
- `AstFuncDec` and `AstStmtReturn` stay with Itay: override checks need the method signature, and `return` needs the function context that `AstFuncDec` sets.
- `AstCallExp` goes to Adi: it is mostly argument checks with `canAssign`, which Adi writes in Step 1.
- Each of us builds in Step 1 the foundation piece our own nodes use most.

### To decide together (Itay & Adi)

- [ ] **`findEntry` for inherited members.** Inside a class, `findEntry(name)` may find the name through the superclass chain (`findMember`), which returns a `TypeClassVarDec`, not a `SymbolTableEntry`. Proposal: `findEntry` always returns a `SymbolTableEntry`; for a member found in a superclass it wraps it in a new entry with `kind = FUNC` if `member.t` is a `TypeFunction`, otherwise `kind = VAR`. The class's own members are entered into the table the same way (fields as VAR, methods as FUNC). Adi's `AstVarSimple` and `AstCallExp` rely on this.
- [ ] **`nil = nil`.** Not covered by the PDF. `Types.canCompare` currently returns `false` (nil is neither a class nor an array). Keep it, or allow it – a one-line change either way.
- [ ] **Remove the ex2 debug prints from the AST node constructors.** 32 constructors print lines like `====================== var -> var DOT ID( x )` to the console on every parse. They do not affect the output file, but clutter the console when debugging. Do it in one commit when neither of us has open changes in `src/ast/`, to avoid merge conflicts.

### Step 3 – Together (10/12 – 16/12)

- [ ] All 20 provided tests pass
- [ ] Bugs fixed, each other's PRs reviewed
- [ ] `make` works from a clean checkout and does **not** run the debug steps (PDF §5)
- [ ] `self-check-ex3.zip` passes on nova; `ids.txt` correct; zip named `<ID>.zip`
- [ ] **Submitted by 16/12** (one day early)

### Notes

- The expected output for test 19 is misnamed: `TEST_19_Data_Members_Access_Expected_Output.txt` (missing `_Error`).
- A build that fails to compile = grade 0, no resubmission.
