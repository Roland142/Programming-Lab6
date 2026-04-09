package commands;

import elements.HumanBeing;
import network.Response;
import managers.CollectionManager;
import exceptions.InvalidDataException;

/**
 * Команда insert {key} — добавляет новый элемент с заданным ключом.
 */
public class Insert extends Command {
    private final CollectionManager collectionManager;

    public Insert(CollectionManager collectionManager) {
        super("insert");
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(String[] args, HumanBeing obj) {
        if (args == null || args.length == 0) {
            return new Response("Ошибка: укажите ключ. Использование: insert {key}", false);
        }
        if (obj == null) {
            return new Response("Ошибка: объект HumanBeing не передан", false);
        }
        try {
            long key = Long.parseLong(args[0]);
            long nextId = collectionManager.getCollection().values().stream()
                    .mapToLong(HumanBeing::getId).max().orElse(0) + 1;
            obj.setId(nextId);
            collectionManager.insert(key, obj);
            return new Response("Элемент успешно добавлен с ключом " + key, true);
        } catch (NumberFormatException e) {
            return new Response("Ошибка: ключ должен быть числом типа long", false);
        } catch (InvalidDataException e) {
            return new Response("Ошибка данных: " + e.getMessage(), false);
        }
    }
}
