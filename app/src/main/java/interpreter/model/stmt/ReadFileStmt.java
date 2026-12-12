package interpreter.model.stmt;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.exceptions.TypeCheckException;
import interpreter.model.PrgState;
import interpreter.model.adt.IDictionary;
import interpreter.model.exp.IExp;
import interpreter.model.type.IType;
import interpreter.model.type.IntType;
import interpreter.model.type.StringType;
import interpreter.model.value.IntValue;
import interpreter.model.value.StringValue;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Optional;

public record ReadFileStmt(IExp exp, String varName) implements IStmt {
    @Override
    public Optional<PrgState> execute(PrgState state) throws MyException {
        var symTable = state.getSymTable();

        if(!symTable.isDefined(varName))
            throw new StatementException("readfile: variable " + varName + " is not declared");
        if(!(symTable.lookup(varName).getType() instanceof IntType))
            throw new StatementException("readfile: variable " + varName + " is not an integer");
        if(!(exp.eval(symTable, state.getHeap()) instanceof StringValue fileName))
            throw new StatementException("readfile: expression " + exp.eval(symTable, state.getHeap()) + " is not a string");

        var fileTable = state.getFileTable();
        if(!fileTable.isDefined(fileName))
            throw new StatementException("readfile: file " + fileName + " is not declared");

        BufferedReader reader = fileTable.lookup(fileName);
        try{
            String line = reader.readLine();
            int value = (line == null || line.isEmpty()) ? 0 : Integer.parseInt(line);
            symTable.update(varName, new IntValue(value));
        }catch (IOException e){
            throw new StatementException("readfile: cannot read from " + fileName
                + ": " + e.getMessage());
        }
        catch (NumberFormatException e){
            throw new StatementException("readfile: " + fileName + " does not contain an integer");
        }
        return Optional.empty();
    }

    @Override
    public IDictionary<String, IType> typeCheck(IDictionary<String, IType> typeEnv) throws MyException {
        if(!typeEnv.isDefined(varName))
            throw new TypeCheckException("readfile: variable " + varName + " is not declared");
        IType typeVar = typeEnv.lookup(varName);
        IType typeExp = exp.typeCheck(typeEnv);
        if(!typeVar.equals(new IntType()))
            throw new TypeCheckException("readfile: variable " + varName + " is not an integer");
        if(!typeExp.equals(new StringType()))
            throw new TypeCheckException("readfile: expression " + exp + " is not a string");
        return typeEnv;
    }

    @Override
    public String toString() {
        return "readFile(" + exp + ", " + varName + ")";
    }
}
