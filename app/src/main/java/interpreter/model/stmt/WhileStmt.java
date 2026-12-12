package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.type.IType;
import  interpreter.model.value.BoolValue;

import java.util.Optional;

public record WhileStmt(IExp cond, IStmt body) implements IStmt {
    @Override
    public String toString() {
        return "while(" + cond + ") { " + body + " }";
    }

    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        if(!(cond.eval(state.getSymTable(), state.getHeap()) instanceof BoolValue(boolean b)))
            throw new StatementException("Condition is not a boolean");
        if(b){
            state.getExeStack().push(this);
            state.getExeStack().push(body);
        }
        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typeCheck(IDictionary<String, IType> typeEnv) throws MyException {
        if(!cond.typeCheck(typeEnv).equals(new interpreter.model.type.BoolType()))
            throw new TypeCheckException("Condition is not a boolean");
        body.typeCheck(typeEnv.copy());
        return typeEnv;
    }
}
