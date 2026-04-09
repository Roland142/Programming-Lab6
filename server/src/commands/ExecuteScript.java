package commands;

import elements.HumanBeing;
import network.Response;

/**
 * Серверный обработчик execute_script.
 * Файл выполняется на клиенте — сервер только фиксирует команду в истории.
 */
public class ExecuteScript extends Command {

    public ExecuteScript() {
        super("execute_script");
    }

    @Override
    public Response execute(String[] args, HumanBeing obj) {
        return new Response("", true);
    }
}
