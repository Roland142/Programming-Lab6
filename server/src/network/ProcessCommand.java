package network;

import managers.CommandManager;

/** Модуль 3 — передача команды в CommandManager и получение Response. */
public class ProcessCommand {

    public static Response process(Request request, CommandManager commandManager) {
        return commandManager.execute(
            request.getCommandName(),
            request.getArgs(),
            request.getHumanBeing()
        );
    }
}
