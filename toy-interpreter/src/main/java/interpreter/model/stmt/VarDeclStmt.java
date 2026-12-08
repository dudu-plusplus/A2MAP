package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.type.IType;
import java.util.Optional;

public class VarDeclStmt implements IStmt
{
    private final String name;
    private final IType typ;

    public VarDeclStmt(String name, IType typ)
    {
        this.name = name;
        this.typ = typ;
    }

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException
    {
        var symTable = state.getSymTable();
        if (symTable.isDefined(this.name))
        {
            throw new StatementException("Variable " + this.name + " already exists in the symTable.");
        }
        symTable.put(this.name, this.typ.defaultValue());
        return Optional.empty();
    }

    @Override
    public String toString()
    {
        return this.typ.toString() + " " + this.name;
    }
}