package interpreter.model;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.stmt.NopStmt;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrgStateTest {

    @Test
    void idsAreDistinct() {
        PrgState first = PrgState.of(new NopStmt());
        PrgState second = PrgState.of(new NopStmt());

        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    void isNotCompletedReflectsTheExeStack() throws MyException {
        PrgState state = PrgState.of(new NopStmt());

        assertTrue(state.isNotCompleted());   // the program is on the stack
        state.oneStep();                      // pops and runs nop
        assertFalse(state.isNotCompleted());  // the stack is now empty
    }

    @Test
    void oneStepOnAnEmptyStackThrows() throws MyException {
        PrgState state = PrgState.of(new NopStmt());
        state.oneStep();                      // empty the stack

        assertThrows(StatementException.class, state::oneStep);
    }
}
