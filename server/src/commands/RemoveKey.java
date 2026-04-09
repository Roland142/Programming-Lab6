package commands;

import elements.HumanBeing;
import network.Response;
import managers.CollectionManager;
import exceptions.EmptyCollectionException;

/** Команда remove_key {key} — удаляет элемент по ключу. */
public class RemoveKey extends Command {
    private final CollectionManager collectionManager;

    public RemoveKey(CollectionManager collectionManager) {
        super("remove_key");
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(String[] args, HumanBeing obj) {
        if (args == null || args.length == 0) {
            return new Response("Ошибка: укажите ключ. Использование: remove_key {key}", false);
        }
        try {
            long key = Long.parseLong(args[0]);
            collectionManager.removeKey(key);
            return new Response("Элемент с ключом " + key + " удалён", true);
        } catch (NumberFormatException e) {
            return new Response("Ошибка: ключ должен быть числом типа long", false);
        } catch (EmptyCollectionException e) {
            return new Response("Ошибка: " + e.getMessage(), false);
        }
    }
}
