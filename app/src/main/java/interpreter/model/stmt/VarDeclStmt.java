package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.type.IType;

import java.util.Optional;

public record VarDeclStmt(String name, IType type) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var symTable = state.getSymTable();
        if (symTable.isDefined(name)) {
            throw new StatementException("Variable " + name + " is already defined.");
        }
        symTable.put(name, type.defaultValue());
        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typeCheck(IDictionary<String, IType> typeEnv) throws MyException {
        if(typeEnv.isDefined(name)) {
            throw new TypeCheckException("Variable " + name + " is already defined.");
        } else {
            typeEnv.put(name, type);
            return typeEnv;
        }
    }

    @Override
    public String toString() {
        return type.toString() + " " + name;
    }
}
