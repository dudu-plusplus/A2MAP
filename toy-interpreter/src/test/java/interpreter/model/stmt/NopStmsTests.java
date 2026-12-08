package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.adt.MyDictionary;
import interpreter.model.adt.MyHeap;
import interpreter.model.adt.MyList;
import interpreter.model.adt.MyStack;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NopStmsTests
{
    @Test
    void nopStmtRuleS6() throws MyException
    {
        PrgState state = new PrgState(
                new MyStack<>(),
                new MyDictionary<>(),
                new MyList<>(),
                new MyDictionary<>(),
                new MyHeap(),
                new NopStmt()
        );
        state.getExeStack().pop();
        IStmt nop = new NopStmt();
        assertEquals(Optional.empty(), nop.execute(state));
        assertTrue(state.getExeStack().isEmpty());
    }
}