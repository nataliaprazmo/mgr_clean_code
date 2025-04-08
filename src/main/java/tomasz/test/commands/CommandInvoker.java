package tomasz.test.commands;

import org.springframework.stereotype.Component;
import tomasz.test.adapters.LoggerAdapter;
import tomasz.test.exceptions.CustomException;
import tomasz.test.loggers.DatabaseLogger;
import tomasz.test.loggers.LogLevel;
import tomasz.test.loggers.Logger;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.atomic.AtomicReference;

// start L4 command invoker
@Component
public class CommandInvoker {
    private final Deque<Command> commandHistory = new ArrayDeque<>();
    private final Deque<Command> undoneCommands = new ArrayDeque<>();
    private final Logger logger = new LoggerAdapter(DatabaseLogger.getInstance());
    private final int maxHistorySize = 100;

    public <T> int execute(Command command, AtomicReference<T> resultHolder) {
        try {
            command.execute();
            commandHistory.push(command);
            undoneCommands.clear();

            if (commandHistory.size() > maxHistorySize) {
                commandHistory.removeLast();
            }

            logger.log(LogLevel.INFO, "Executed command: " + command.getClass().getSimpleName());

            if (command instanceof ResultProvider) {
                T result = ((ResultProvider<T>) command).getResult();
                if (resultHolder != null) {
                    resultHolder.set(result);
                }
            }

            return 0; // sukces

        } catch (CustomException e) {
            logger.log(LogLevel.ERROR, "Command failed: " + command.getClass().getSimpleName()
                    + " - " + e.getMessage());
            return -1; // błąd
        }
    }

    public int undo() {
        if (!commandHistory.isEmpty()) {
            Command command = commandHistory.pop();
            try {
                command.undo();
                undoneCommands.push(command);
                logger.log(LogLevel.INFO, "Undone command: " + command.getClass().getSimpleName());
                return 0; // sukces
            } catch (CustomException e) {
                commandHistory.push(command);
                logger.log(LogLevel.ERROR, "Undo failed: " + command.getClass().getSimpleName()
                        + " - " + e.getMessage());
                return -1; // błąd
            }
        }
        return -1; // brak komendy do cofnięcia
    }

    public int redo() {
        if (!undoneCommands.isEmpty()) {
            Command command = undoneCommands.pop();
            try {
                command.execute();
                commandHistory.push(command);
                logger.log(LogLevel.INFO, "Redone command: " + command.getClass().getSimpleName());
                return 0; // sukces
            } catch (CustomException e) {
                undoneCommands.push(command);
                logger.log(LogLevel.ERROR, "Redo failed: " + command.getClass().getSimpleName()
                        + " - " + e.getMessage());
                return -1; // błąd
            }
        }
        return -1; // brak komendy do powtórzenia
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
