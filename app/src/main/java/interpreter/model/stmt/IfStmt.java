package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.exp.IExp;
import interpreter.model.value.BoolValue;

import java.util.Optional;

public record IfStmt(IExp cond, IStmt thenS, IStmt elseS) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException{
        var symTable = state.getSymTable();
        if (!(cond.eval(symTable, state.getHeap()) instanceof BoolValue(boolean c)))
            throw new StatementException("Condition is not a boolean");
        if (c) {
            state.getExeStack().push(thenS);
        } else {
            state.getExeStack().push(elseS);
        }
        return Optional.empty();
    }

    @Override
    public String toString() {
        return "if(" + cond.toString() + ") then(" + thenS.toString() + ") else(" + elseS.toString() + ")";
    }

}
