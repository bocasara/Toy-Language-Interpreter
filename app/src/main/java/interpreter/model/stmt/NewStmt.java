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

public record NewStmt(String varName, IExp exp) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var symTable = state.getSymTable();
        if (!symTable.isDefined(varName))
            throw new StatementException("new: variable " + varName + " is not defined");
        if (!(symTable.lookup(varName).getType() instanceof RefType refType))
            throw new StatementException("new: variable " + varName + " is not a reference");

        IValue value = exp.eval(symTable, state.getHeap());
        if (!value.getType().equals(refType.inner()))
            throw new StatementException("new: type of expression does not match the location type of " + varName);

        int address = state.getHeap().allocate(value);
        symTable.update(varName, new RefValue(address, value.getType()));
        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typeCheck(IDictionary<String, IType> typeEnv) throws MyException {
        if(!typeEnv.isDefined(varName))
            throw new TypeCheckException("new: variable " + varName + " is not defined");
        IType typeVar = typeEnv.lookup(varName);
        IType typeExp = exp.typeCheck(typeEnv);
        if(!typeVar.equals(new RefType(typeExp)))
            throw new TypeCheckException("new: the variable has type " + typeVar + ", the expression has type " + typeExp);
        return typeEnv;
    }

    @Override
    public String toString() {
        return "new(" + varName + ", " + exp + ")";
    }
}
