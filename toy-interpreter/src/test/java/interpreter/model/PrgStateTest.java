package interpreter.model;

import interpreter.exceptions.ADTException;
import interpreter.exceptions.MyException;
import interpreter.model.stmt.NopStmt;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PrgStateTest
{
    @Test
    void uniqueIdsAcrossInstances()
    {
        PrgState first = PrgState.of(new NopStmt());
        PrgState second = PrgState.of(new NopStmt());

        assertNotEquals(first.getId(), second.getId());
        assertTrue(second.getId() > first.getId());
        assertTrue(first.toString().startsWith("Id: " + first.getId() + "\n"));
    }

    @Test
    void isNotCompletedTracksExeStack() throws ADTException
    {
        PrgState state = PrgState.of(new NopStmt());
        assertTrue(state.isNotCompleted());

        state.getExeStack().pop();
        assertFalse(state.isNotCompleted());
    }

    @Test
    void oneStepPopsAndExecutesStatement() throws MyException
    {
        PrgState state = PrgState.of(new NopStmt());
        Optional<PrgState> result = state.oneStep();

        assertEquals(Optional.empty(), result);
        assertFalse(state.isNotCompleted());
    }

    @Test
    void oneStepThrowsWhenExeStackEmpty() throws ADTException
    {
        PrgState state = PrgState.of(new NopStmt());
        state.getExeStack().pop();

        assertThrows(MyException.class, state::oneStep);
    }
}