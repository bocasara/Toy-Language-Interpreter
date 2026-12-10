package interpreter.controller;

import interpreter.exceptions.MyException;
import interpreter.exceptions.StatementException;
import interpreter.model.PrgState;
import interpreter.model.adt.IStack;
import interpreter.model.stmt.IStmt;
import interpreter.repository.IRepository;
import interpreter.controller.GarbageCollector;

import java.util.List;

import static interpreter.controller.GarbageCollector.getAddrFromSymTable;
import static interpreter.controller.GarbageCollector.safeGarbageCollector;

public class Controller {
    private IRepository repository;
    private boolean displayFlag;

    public Controller(IRepository repository) {
        this.repository = repository;
        this.displayFlag = true;
    }

    public Controller(IRepository repository, boolean displayFlag) {
        this.repository = repository;
        this.displayFlag = displayFlag;
    }

    public void setDisplayFlag(boolean displayFlag) {
        this.displayFlag = displayFlag;
    }

    public PrgState oneStep(PrgState state) throws MyException{
        IStack<IStmt> stack = state.getExeStack();

        if(stack.isEmpty()){
            throw new StatementException("PrgState stack is empty");
        }

        IStmt crtStmt = stack.pop();
        crtStmt.execute(state);
        return state;
    }

    public void allStep() throws MyException{
        List<PrgState> prgList = repository.getPrgList();
        for (PrgState prg : prgList) {
            repository.logPrgStateExec(prg);
            if(displayFlag){
                System.out.println(prg.toString());
            }

            while(!prg.getExeStack().isEmpty()){
                oneStep(prg);
                repository.logPrgStateExec(prg);
                prg.getHeap().setContent(safeGarbageCollector(getAddrFromSymTable(prg.getSymTable().toMap().values()), prg.getHeap().getContent()));
                repository.logPrgStateExec(prg);
                if(displayFlag){
                    System.out.println(prg.toString());
                }
            }
        }
    }
}