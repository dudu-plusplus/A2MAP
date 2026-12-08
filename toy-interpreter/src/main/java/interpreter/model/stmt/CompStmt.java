package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.adt.IStack;
import interpreter.model.PrgState;
import java.util.Optional;

public class CompStmt implements IStmt
{
    private final IStmt first;
    private final IStmt snd;

    public CompStmt(IStmt first, IStmt snd)
    {
        this.first = first;
        this.snd = snd;
    }

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException
    {
        IStack<IStmt> stk = state.getExeStack();
        stk.push(snd);
        stk.push(first);
        return Optional.empty();
    }

    @Override
    public String toString()
    {
        return "(" + first.toString() + ";" + snd.toString() + ")";
    }
}