package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.stmt.IStmt;
import interpreter.repository.IRepository;

public class Controller
{
    private final IRepository repo;
    private final boolean displayFlag;

    public Controller(IRepository repo, boolean displayFlag)
    {
        this.repo = repo;
        this.displayFlag = displayFlag;
    }

    public PrgState oneStep(PrgState state) throws MyException
    {
        var stk = state.getExeStack();
        if (stk.isEmpty())
        {
            throw new MyException("Execution stack is empty.");
        }
        IStmt crtStmt = stk.pop();
        return crtStmt.execute(state).orElse(state);
    }

    public void allStep() throws MyException
    {
        PrgState prg = this.repo.getPrgList().get(0);
        this.repo.logPrgStateExec(prg);
        while (!prg.getExeStack().isEmpty())
        {
            oneStep(prg);
            this.repo.logPrgStateExec(prg);
            prg.getHeap().setContent(GarbageCollector.safeGarbageCollector(
                    GarbageCollector.getAddrFromSymTable(prg.getSymTable().toMap().values()),
                    prg.getHeap().getContent()
            ));
            this.repo.logPrgStateExec(prg);
            display(prg);
        }
    }

    private void display(PrgState prg)
    {
        if (this.displayFlag)
        {
            System.out.println(prg);
        }
    }
}