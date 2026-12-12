package interpreter.repository;

import interpreter.exceptions.MyException;
import interpreter.exceptions.RepositoryException;
import interpreter.model.PrgState;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class Repository implements IRepository {
    private List<PrgState> prgStates;
    private final String logFilePath;

    public Repository(PrgState initialPrgState, String logFilePath) {
        this.prgStates = new ArrayList<>();
        this.prgStates.add(initialPrgState);
        this.logFilePath = logFilePath;
    }

    @Override
    public List<PrgState> getPrgList() {
        return new ArrayList<>(prgStates);
    }

    @Override
    public void setPrgList(List<PrgState> prgList) {
        this.prgStates = new ArrayList<>(prgList);
    }

    @Override
    public void logPrgStateExec(PrgState state) throws MyException {
        try (var logFile = new PrintWriter(new BufferedWriter(new FileWriter(logFilePath, true)))) {
            logFile.println(state.toLogString());
        } catch (IOException e) {
            throw new RepositoryException("Cannot write the log file " + logFilePath + ": " + e.getMessage());
        }
    }

    public void display(PrgState state) {
        System.out.println(state);
    }
}
