package interpreter.model.exp;

import interpreter.exceptions.MyException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.type.IType;
import interpreter.model.value.IValue;

public record ValExp(IValue value) implements IExp {

    @Override
    public IValue eval(IDictionary<String, IValue> symTable, IHeap heap) throws MyException {
        return value;
    }

    @Override
    public IType typeCheck(IDictionary<String, IType> typeEnv) {
        return value.getType();
    }

    @Override
    public String toString() {
        return value.toString();
    }


}
