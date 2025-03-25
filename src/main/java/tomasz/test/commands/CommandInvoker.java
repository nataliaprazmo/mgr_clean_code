package tomasz.test.commands;

import org.springframework.stereotype.Component;
import tomasz.test.adapters.LoggerAdapter;
import tomasz.test.exceptions.CustomException;
import tomasz.test.loggers.DatabaseLogger;
import tomasz.test.loggers.LogLevel;
import tomasz.test.loggers.Logger;

import java.util.ArrayDeque;
import java.util.Deque;

// start L4 command invoker
@Component
public class CommandInvoker {
    private final Deque<Command> commandHistory = new ArrayDeque<>();
    private final Deque<Command> undoneCommands = new ArrayDeque<>();
    private final Logger logger = new LoggerAdapter(DatabaseLogger.getInstance());
    private final int maxHistorySize = 100;

    public <T> T execute(Command command) throws CustomException {
        try {
            command.execute();
            commandHistory.push(command);
            undoneCommands.clear(); // Clear redo stack when new command is executed

            // Maintain history size
            if (commandHistory.size() > maxHistorySize) {
                commandHistory.removeLast();
            }

            logger.log(LogLevel.INFO, "Executed command: " + command.getClass().getSimpleName());

            if (command instanceof ResultProvider) {
                return ((ResultProvider<T>) command).getResult();
            }
            return null;
        } catch (CustomException e) {
            logger.log(LogLevel.ERROR, "Command failed: " + command.getClass().getSimpleName()
                    + " - " + e.getMessage());
            throw e;
        }
    }

    public void undo() throws CustomException {
        if (!commandHistory.isEmpty()) {
            Command command = commandHistory.pop();
            try {
                command.undo();
                undoneCommands.push(command);
                logger.log(LogLevel.INFO, "Undone command: " + command.getClass().getSimpleName());
            } catch (CustomException e) {
                commandHistory.push(command); // Put it back if undo fails
                logger.log(LogLevel.ERROR, "Undo failed: " + command.getClass().getSimpleName()
                        + " - " + e.getMessage());
                throw e;
            }
        }
    }

    public void redo() throws CustomException {
        if (!undoneCommands.isEmpty()) {
            Command command = undoneCommands.pop();
            try {
                command.execute();
                commandHistory.push(command);
                logger.log(LogLevel.INFO, "Redone command: " + command.getClass().getSimpleName());
            } catch (CustomException e) {
                undoneCommands.push(command); // Put it back if redo fails
                logger.log(LogLevel.ERROR, "Redo failed: " + command.getClass().getSimpleName()
                        + " - " + e.getMessage());
                throw e;
            }
        }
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
