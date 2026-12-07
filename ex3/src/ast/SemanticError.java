package ast;

public class SemanticError extends Exception
{
    public int line;
    public SemanticError(int line)
    {
        super("Semantic error in line " + line);
        this.line = line;
    }
    
}
