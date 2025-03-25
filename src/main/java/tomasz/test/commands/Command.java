package tomasz.test.commands;

import tomasz.test.exceptions.CustomException;

// start L4 command
public interface Command {
    void execute() throws CustomException;

    void undo() throws CustomException;
}
