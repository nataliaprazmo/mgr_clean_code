package tomasz.test.commands;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import tomasz.test.adapters.LoggerAdapter;
import tomasz.test.exceptions.CommandException;
import tomasz.test.exceptions.CustomException;
import tomasz.test.loggers.DatabaseLogger;
import tomasz.test.loggers.LogLevel;
import tomasz.test.loggers.Logger;

import java.util.ArrayDeque;
import java.util.Deque;

// start L4 command invoker
@Component
public class CommandInvoker {
    // T9 jeden poziom abstrakcji top to bottom
    // Poziom L1 - deklaracje pól (najwyższy poziom abstrakcji)
    private final Deque<Command> commandHistory = new ArrayDeque<>();
    private final Deque<Command> undoneCommands = new ArrayDeque<>();
    private final Logger logger = new LoggerAdapter(DatabaseLogger.getInstance());
    // T9 wyeliminowanie magicznej liczby
    private static final int MAX_HISTORY_SIZE = 100;

//    public <T> T execute(Command command) throws CustomException {
//        try {
//            command.execute();
//            commandHistory.push(command);
//            undoneCommands.clear(); // Clear redo stack when new command is executed
//
//            // Maintain history size
//            if (commandHistory.size() > 100) { // maxHistorySize
//                commandHistory.removeLast();
//            }
//
//            logger.log(LogLevel.INFO, "Executed command: " + command.getClass().getSimpleName());
//
//            if (command instanceof ResultProvider) {
//                return ((ResultProvider<T>) command).getResult();
//            }
//            return null;
//        } catch (CustomException e) {
//            logger.log(LogLevel.ERROR, "Command failed: " + command.getClass().getSimpleName()
//                    + " - " + e.getMessage());
//            throw e;
//        }
//    }

    // public <T> int execute(Command command, AtomicReference<T> resultHolder) {
    // Poziom L2 - główne metody publiczne
    // T9 skrócenie metody
    public <T> T execute(Command command) throws CustomException {
        try {
            // wydzielenie różnych funkcjonalności w funkcje
            // Wywołania metod niższego poziomu (L3)
            executeCommand(command);
            updateCommandHistory(command);
            logCommandExecution(command, LogLevel.INFO, "Executed command");

            return getCommandResult(command);
        } catch (CustomException e) {
            logCommandFailure(command, e);
            // T9 wyjątek zamiast kodu błędu
            // return -1; // błąd
            throw e;
        }
    }

    // Poziom L3 - metody pomocnicze o jednej odpowiedzialności
    // T9 jedna rola funkcji
    private void executeCommand(Command command) throws CustomException {
        command.execute(); // Poziom L4 - najniższy poziom abstrakcji
    }

    // T9 jedna rola funkcji
    private void updateCommandHistory(Command command) {
        commandHistory.push(command); // Poziom L4
        undoneCommands.clear(); // Clear redo stack when new command is executed // Poziom L4

        // Maintain history size
        if (commandHistory.size() > MAX_HISTORY_SIZE) {
            commandHistory.removeLast(); // Poziom L4
        }
    }

    // T9 jedna rola funkcji
    private void logCommandExecution(Command command, LogLevel level, String prefix) {
        logger.log(level, prefix + ": " + command.getClass().getSimpleName());
    }

    // T9 jedna rola funkcji
    private <T> T getCommandResult(Command command) {
        if (command instanceof ResultProvider) {
            return ((ResultProvider<T>) command).getResult();
        }
        return null;
    }

    // T9 jedna rola funkcji
    private void logCommandFailure(Command command, CustomException e) {
        logger.log(LogLevel.ERROR, "Command failed: " + command.getClass().getSimpleName()
                + " - " + e.getMessage());
    }

    // public int undo() {
    public void undo() throws CustomException {
        if (!canUndo()) {
            // T9 wyjątek zamiast kodu błędu
            // przeniesione z końca
            throw new CommandException("No commands to undo", HttpStatus.BAD_REQUEST);
        }

        Command command = commandHistory.pop();
        try {
            command.undo();
            undoneCommands.push(command);
            logCommandExecution(command, LogLevel.INFO, "Undone command");
        } catch (CustomException e) {
            commandHistory.push(command); // Put it back if undo fails
            logCommandFailure(command, e);
            // T9 wyjątek zamiast kodu błędu
            // return -1; // błąd
            throw e;
        }
        // przeniesione na początek
        // return -1; // błąd
    }

    // public int redo() {
    public void redo() throws CustomException {
        if (!canRedo()) {
            // T9 wyjątek zamiast kodu błędu
            // przeniesione z końca
            throw new CommandException("No commands to redo", HttpStatus.BAD_REQUEST);
        }

        Command command = undoneCommands.pop();
        try {
            command.execute();
            commandHistory.push(command);
            logCommandExecution(command, LogLevel.INFO, "Redone command");
        } catch (CustomException e) {
            undoneCommands.push(command); // Put it back if redo fails
            logCommandFailure(command, e);
            // T9 wyjątek zamiast kodu błędu
            // return -1; // błąd
            throw e;
        }

        // przeniesione na początek
        // return -1;
    }

    public void clearHistory() {
        commandHistory.clear();
        undoneCommands.clear();
        logger.log(LogLevel.INFO, "Command history cleared");
    }

    public boolean canUndo() {
        return !commandHistory.isEmpty();
    }

    public boolean canRedo() {
        return !undoneCommands.isEmpty();
    }

    public interface ResultProvider<T> {
        T getResult();
    }
}
