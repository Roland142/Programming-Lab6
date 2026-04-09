package network;

import elements.HumanBeing;
import java.io.Serializable;

/**
 * Объект запроса от клиента к серверу.
 * Содержит имя команды, аргументы и (возможно) объект HumanBeing.
 */
public class Request implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String commandName;
    private final String[] args;
    private final HumanBeing humanBeing;

    public Request(String commandName, String[] args, HumanBeing humanBeing) {
        this.commandName = commandName;
        this.args = args;
        this.humanBeing = humanBeing;
    }

    public String getCommandName() { return commandName; }

    public String[] getArgs() { return args; }

    public HumanBeing getHumanBeing() { return humanBeing; }
}
