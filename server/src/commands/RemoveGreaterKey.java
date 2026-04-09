package commands;

import elements.HumanBeing;
import network.Response;
import managers.CollectionManager;
import exceptions.EmptyCollectionException;

/** Команда remove_greater_key {key} — удаляет элементы с ключом больше заданного. */
public class RemoveGreaterKey extends Command {
    private final CollectionManager collectionManager;

    public RemoveGreaterKey(CollectionManager collectionManager) {
        super("remove_greater_key");
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(String[] args, HumanBeing obj) {
        if (args == null || args.length == 0) {
            return new Response("Ошибка: укажите ключ. Использование: remove_greater_key {key}", false);
        }
        try {
            long key = Long.parseLong(args[0]);
            collectionManager.removeGreaterKey(key);
            return new Response("Элементы с ключом больше " + key + " удалены", true);
        } catch (NumberFormatException e) {
            return new Response("Ошибка: ключ должен быть числом типа long", false);
        } catch (EmptyCollectionException e) {
            return new Response("Ошибка: " + e.getMessage(), false);
        }
    }
}
