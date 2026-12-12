package interpreter.model.exp;

import interpreter.exceptions.ExpressionException;
import interpreter.exceptions.MyException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.adt.IDictionary;
import interpreter.model.adt.IHeap;
import interpreter.model.type.BoolType;
import interpreter.model.type.IType;
import interpreter.model.value.BoolValue;
import interpreter.model.value.IValue;

public record LogicExp(LogicOp op, IExp left, IExp right) implements IExp {

    @Override
    public IValue eval(IDictionary<String, IValue> symTable, IHeap heap) throws MyException {
        if(!(left.eval(symTable, heap) instanceof interpreter.model.value.BoolValue(boolean b1)))
            throw new ExpressionException("Left operand is not a boolean");

        if (op == LogicOp.NOT) {
            return new BoolValue(!b1);
        }

        if(!(right.eval(symTable,heap ) instanceof interpreter.model.value.BoolValue(boolean b2)))
            throw new ExpressionException("Right operand is not a boolean");
        return switch (op) {
            case AND -> new BoolValue(b1 && b2);
            case OR -> new BoolValue(b1 || b2);
            default -> throw new ExpressionException("Invalid logical operator");
        };
    }

    @Override
    public IType typeCheck(IDictionary<String, IType> typeEnv) throws MyException {
        IType t1 = left.typeCheck(typeEnv);
        if (!t1.equals(new BoolType()))
            throw new TypeCheckException("first operand of " + this + " is not a boolean");
        if (op != LogicOp.NOT) {
            IType t2 = right.typeCheck(typeEnv);
            if (!t2.equals(new BoolType()))
                throw new TypeCheckException("second operand of " + this + " is not a boolean");
        }
        return new BoolType();
    }


    @Override
    public String toString() {
        if (op == LogicOp.NOT) {
            return "(" + op + " " + left + ")";
        }
        return "(" + left + " " + op + " " + right + ")";
    }

}
