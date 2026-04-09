package commands;

import elements.HumanBeing;
import network.Response;
import managers.CommandManager;

import java.util.stream.Collectors;

/** Команда history — возвращает последние 12 выполненных команд. */
public class History extends Command {
    private final CommandManager commandManager;

    public History(CommandManager commandManager) {
        super("history");
        this.commandManager = commandManager;
    }

    @Override
    public Response execute(String[] args, HumanBeing obj) {
        var deque = commandManager.getLastCommands();
        String history = deque.stream()
                .collect(Collectors.joining("\n"));
        if (history.isEmpty()) {
            return new Response("История команд пуста", true);
        }
        return new Response("Последние команды:\n" + history, true);
    }
}
