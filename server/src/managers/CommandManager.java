package managers;

import commands.Command;
import elements.HumanBeing;
import network.Response;

import java.util.ArrayDeque;
import java.util.HashMap;

/**
 * Менеджер команд сервера.
 * Регистрирует команды, выполняет их и возвращает Response.
 */
public class CommandManager {
    private final HashMap<String, Command> commands = new HashMap<>();
    private final ArrayDeque<String> lastCommands = new ArrayDeque<>();

    public void addCommand(Command command) {
        commands.put(command.getName(), command);
    }

    /**
     * Выполняет команду по имени и возвращает Response.
     */
    public Response execute(String name, String[] args, HumanBeing obj) {
        Command command = commands.get(name);
        if (command == null) {
            return new Response("Неизвестная команда: " + name, false);
        }
        Response response = command.execute(args, obj);
        if (response.isSuccess()) {
            if (lastCommands.size() >= 12) {
                lastCommands.removeFirst();
            }
            lastCommands.addLast(name);
        }
        return response;
    }

    public HashMap<String, Command> getCommands() { return commands; }

    public ArrayDeque<String> getLastCommands() { return lastCommands; }
}
