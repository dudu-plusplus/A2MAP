package interpreter.model;

import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.adt.IList;
import interpreter.model.adt.IStack;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyHeap;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import interpreter.model.stmt.IStmt;
import interpreter.model.value.IValue;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

public class PrgState
{
    private static final AtomicInteger nextId = new AtomicInteger(1);

    private final int id;
    private IStack<IStmt> exeStack;
    private IDictionary<String, IValue> symTable;
    private IList<IValue> out;
    private IDictionary<StringValue, BufferedReader> fileTable;
    private IHeap heap;
    private IStmt originalProgram;

    public PrgState(
            IStack<IStmt> exeStack,
            IDictionary<String, IValue> symTable,
            IList<IValue> out,
            IDictionary<StringValue, BufferedReader> fileTable,
            IHeap heap,
            IStmt program
    )
    {
        this.id = nextId.getAndIncrement();
        this.exeStack = exeStack;
        this.symTable = symTable;
        this.out = out;
        this.fileTable = fileTable;
        this.heap = heap;
        this.originalProgram = program;
        this.exeStack.push(program);
    }

    public static PrgState of(IStmt program)
    {
        return new PrgState(
                new MyStack<>(),
                new MyDictionary<>(),
                new MyList<>(),
                new MyDictionary<>(),
                new MyHeap(),
                program
        );
    }

    public int getId()
    {
        return this.id;
    }

    public boolean isNotCompleted()
    {
        return !this.exeStack.isEmpty();
    }

    public Optional<PrgState> oneStep() throws MyException
    {
        if (this.exeStack.isEmpty())
        {
            throw new MyException("Execution stack is empty.");
        }
        IStmt crtStmt = this.exeStack.pop();
        return crtStmt.execute(this);
    }

    public IStack<IStmt> getExeStack()
    {
        return this.exeStack;
    }

    public IDictionary<String, IValue> getSymTable()
    {
        return this.symTable;
    }

    public IList<IValue> getOut()
    {
        return this.out;
    }

    public IDictionary<StringValue, BufferedReader> getFileTable()
    {
        return this.fileTable;
    }

    public IHeap getHeap()
    {
        return this.heap;
    }

    public IStmt getOriginalProgram()
    {
        return this.originalProgram;
    }

    public String toLogString()
    {
        return this.toString() + "\n";
    }

    @Override
    public String toString()
    {
        return "Id: " + this.id +
                "\nExeStack:\n" + this.exeStack +
                "\nSymTable:\n" + this.symTable +
                "\nOut:\n" + this.out +
                "\nFileTable:\n" + this.fileTable +
                "\nHeap:\n" + this.heap +
                "\n----------------------------------------";
    }
}