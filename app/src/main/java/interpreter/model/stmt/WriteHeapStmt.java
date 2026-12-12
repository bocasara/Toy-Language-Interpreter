package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.type.IType;
import interpreter.model.type.RefType;
import interpreter.model.value.IValue;
import interpreter.model.value.RefValue;

import java.util.Optional;

public record WriteHeapStmt(String varName, IExp exp) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var symTable = state.getSymTable();
        var heap = state.getHeap();
        if (!symTable.isDefined(varName))
            throw new StatementException("wH: variable " + varName + " is not defined");
        if (!(symTable.lookup(varName) instanceof RefValue refValue))
            throw new StatementException("wH: variable " + varName + " is not a reference");
        if (!heap.isDefined(refValue.address()))
            throw new StatementException("wH: address " + refValue.address() + " is not allocated in the heap");

        IValue value = exp.eval(symTable, heap);
        if (!value.getType().equals(refValue.locationType()))
            throw new StatementException("wH: type of expression does not match the location type of " + varName);

        heap.update(refValue.address(), value);
        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typeCheck(IDictionary<String, IType> typeEnv) throws MyException {
        if (!typeEnv.isDefined(varName))
            throw new TypeCheckException("wH: variable " + varName + " is not defined");
        IType typeVar = typeEnv.lookup(varName);
        if (!(typeVar instanceof RefType refType))
            throw new TypeCheckException("wH: variable " + varName + " is not a reference");
        IType typeExp = exp.typeCheck(typeEnv);
        if (!typeExp.equals(refType.inner()))
            throw new TypeCheckException("wH: the variable has type " + typeVar + ", the expression has type " + typeExp);
        return typeEnv;
    }

    @Override
    public String toString() {
        return "wH(" + varName + ", " + exp + ")";
    }
}
