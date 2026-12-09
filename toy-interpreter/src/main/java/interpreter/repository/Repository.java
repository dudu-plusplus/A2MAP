package interpreter.repository;

import interpreter.exceptions.RepositoryException;
import interpreter.model.PrgState;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Repository implements IRepository
{
    private List<PrgState> prgStates;
    private String logFilePath;

    public Repository(PrgState state)
    {
        this(state, "log.txt");
    }

    public Repository(PrgState state, String logFilePath)
    {
        this.prgStates = new CopyOnWriteArrayList<>();
        this.prgStates.add(state);
        this.logFilePath = logFilePath;
    }

    @Override
    public void addState(PrgState state)
    {
        this.prgStates.add(state);
    }

    @Override
    public List<PrgState> getPrgList()
    {
        return this.prgStates;
    }

    @Override
    public void setPrgList(List<PrgState> prgList)
    {
        this.prgStates = new CopyOnWriteArrayList<>(prgList);
    }

    @Override
    public void logPrgStateExec(PrgState state) throws RepositoryException
    {
        try (PrintWriter logFile = new PrintWriter(new BufferedWriter(new FileWriter(this.logFilePath, true))))
        {
            logFile.print(state.toLogString());
        }
        catch (IOException e)
        {
            throw new RepositoryException("Error writing to log file: " + e.getMessage());
        }
    }

    @Override
    public String getLogFilePath()
    {
        return this.logFilePath;
    }

    @Override
    public void setLogFilePath(String logFilePath)
    {
        this.logFilePath = logFilePath;
    }
}