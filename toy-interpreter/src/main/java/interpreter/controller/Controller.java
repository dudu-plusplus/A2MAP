package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.stmt.IStmt;
import interpreter.model.value.IValue;
import interpreter.repository.IRepository;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

public class Controller
{
    private final IRepository repo;
    private final boolean displayFlag;
    private ExecutorService executor;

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

    public List<PrgState> removeCompletedPrg(List<PrgState> inPrgList)
    {
        return inPrgList.stream()
                .filter(PrgState::isNotCompleted)
                .collect(Collectors.toList());
    }

    public void oneStepForAllPrg(List<PrgState> prgList) throws MyException
    {
        for (PrgState prg : prgList)
        {
            this.repo.logPrgStateExec(prg);
        }

        List<Callable<PrgState>> callList = prgList.stream()
                .map((PrgState p) -> (Callable<PrgState>) () -> p.oneStep().orElse(null))
                .collect(Collectors.toList());

        List<PrgState> newPrgList;
        try
        {
            List<Future<PrgState>> futures = this.executor.invokeAll(callList);
            newPrgList = futures.stream()
                    .map(future ->
                    {
                        try
                        {
                            return future.get();
                        }
                        catch (InterruptedException e)
                        {
                            Thread.currentThread().interrupt();
                            throw new RuntimeException(e.getMessage(), e);
                        }
                        catch (ExecutionException e)
                        {
                            Throwable cause = e.getCause();
                            throw new RuntimeException(cause != null ? cause.getMessage() : e.getMessage(), cause);
                        }
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
            throw new MyException("Execution interrupted: " + e.getMessage());
        }
        catch (RuntimeException e)
        {
            throw new MyException(e.getMessage());
        }

        prgList.addAll(newPrgList);

        if (!prgList.isEmpty())
        {
            List<IValue> allSymTableValues = prgList.stream()
                    .flatMap(p -> p.getSymTable().toMap().values().stream())
                    .collect(Collectors.toList());
            var heap = prgList.get(0).getHeap();
            heap.setContent(GarbageCollector.safeGarbageCollector(
                    GarbageCollector.getAddrFromSymTable(allSymTableValues),
                    heap.getContent()
            ));
        }

        for (PrgState prg : prgList)
        {
            this.repo.logPrgStateExec(prg);
            this.display(prg);
        }

        this.repo.setPrgList(prgList);
    }

    public void allStep() throws MyException
    {
        this.executor = Executors.newFixedThreadPool(2);
        try
        {
            List<PrgState> prgList = this.removeCompletedPrg(this.repo.getPrgList());
            while (!prgList.isEmpty())
            {
                this.oneStepForAllPrg(prgList);
                prgList = this.removeCompletedPrg(this.repo.getPrgList());
            }
            this.repo.setPrgList(prgList);
        }
        finally
        {
            this.executor.shutdownNow();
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