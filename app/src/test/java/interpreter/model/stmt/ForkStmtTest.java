package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.model.PrgState;
import interpreter.model.exp.ValExp;
import interpreter.model.type.IntType;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

class ForkStmtTest {

    @Test
    void forkCreatesAChildWithACopyOfTheSymTableAndTheSharedStructures() throws MyException {
        PrgState parent = PrgState.of(new NopStmt());
        new VarDeclStmt("v", new IntType()).execute(parent);     // v -> 0 in the parent
        var body = new AssignStmt("v", new ValExp(new IntValue(32)));

        PrgState child = new ForkStmt(body).execute(parent).orElseThrow();

        assertNotEquals(parent.getId(), child.getId());          // a new id
        assertSame(parent.getHeap(), child.getHeap());           // shared
        assertSame(parent.getOut(), child.getOut());             // shared
        assertSame(parent.getFileTable(), child.getFileTable()); // shared
        assertNotSame(parent.getSymTable(), child.getSymTable()); // a copy

        child.oneStep();                                          // v = 32 in the child
        assertEquals(new IntValue(32), child.getSymTable().lookup("v"));
        assertEquals(new IntValue(0), parent.getSymTable().lookup("v")); // parent unchanged
    }

    @Test
    void toStringUsesForkSyntax() {
        assertEquals("fork(nop)", new ForkStmt(new NopStmt()).toString());
    }
}
