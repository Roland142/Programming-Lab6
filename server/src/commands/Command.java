package commands;

import elements.HumanBeing;
import network.Response;
import java.util.Objects;

/**
 * Абстрактная команда сервера.
 * Принимает аргументы и объект HumanBeing (для insert/update, иначе null),
 * возвращает Response с результатом выполнения.
 */
public abstract class Command {
    private final String name;

    public Command(String name) {
        this.name = name;
    }

    public String getName() { return name; }

    /**
     * Выполняет команду и возвращает результат.
     *
     * @param args строка аргументов
     * @param obj  объект HumanBeing (может быть null)
     * @return Response с результатом
     */
    public abstract Response execute(String[] args, HumanBeing obj);

    @Override
    public String toString() { return name; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Command command = (Command) o;
        return Objects.equals(name, command.name);
    }

    @Override
    public int hashCode() { return Objects.hash(name); }
}
