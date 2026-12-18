package interpreter;

import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.MyDictionary;
import interpreter.model.exp.ArithExp;
import interpreter.model.exp.ArithOp;
import interpreter.model.exp.ValExp;
import interpreter.model.exp.VarExp;
import interpreter.model.stmt.AssignStmt;
import interpreter.model.stmt.CompStmt;
import interpreter.model.stmt.IStmt;
import interpreter.model.stmt.IfStmt;
import interpreter.model.stmt.NopStmt;
import interpreter.model.stmt.PrintStmt;
import interpreter.model.stmt.VarDeclStmt;
import interpreter.model.type.IntType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IntValue;
import interpreter.view.Examples;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TypeCheckerTest {

    @Test
    void wellTypedExamplesPass() {
        List<IStmt> wellTyped = List.of(Examples.EX1, Examples.EX2, Examples.EX3,
                Examples.EX4, Examples.EX5, Examples.EX6, Examples.EX7, Examples.EX8,
                Examples.EX9, Examples.EX10, Examples.EX11, Examples.EX13, Examples.EX14);
        for (IStmt program : wellTyped) {
            assertDoesNotThrow(() -> program.typeCheck(new MyDictionary<>()));
        }
    }

    @Test
    void assignmentWithWrongTypeIsRejected() {
        assertThrows(TypeCheckException.class,
                () -> Examples.EX15.typeCheck(new MyDictionary<>()));
    }

    @Test
    void errorInNeverExecutedBranchIsRejected() {
        assertThrows(TypeCheckException.class,
                () -> Examples.EX16.typeCheck(new MyDictionary<>()));
    }

    @Test
    void newOnANonReferenceIsRejected() {
        assertThrows(TypeCheckException.class,
                () -> Examples.EX12.typeCheck(new MyDictionary<>()));
    }

    @Test
    void variableDeclaredInABranchIsNotVisibleAfterwards() {
        IStmt program = new CompStmt(
                new IfStmt(new ValExp(new BoolValue(true)),
                        new VarDeclStmt("x", new IntType()),
                        new NopStmt()),
                new PrintStmt(new VarExp("x")));
        assertThrows(TypeCheckException.class,
                () -> program.typeCheck(new MyDictionary<>()));
    }

    @Test
    void addingABooleanToAnIntegerIsRejected() {
        IStmt program = new CompStmt(new VarDeclStmt("v", new IntType()),
                new AssignStmt("v", new ArithExp(ArithOp.ADD,
                        new ValExp(new IntValue(1)), new ValExp(new BoolValue(true)))));
        assertThrows(TypeCheckException.class,
                () -> program.typeCheck(new MyDictionary<>()));
    }

    @Test
    void anEmptyProgramTypeChecks() {
        assertDoesNotThrow(() -> new NopStmt().typeCheck(new MyDictionary<>()));
    }
}
