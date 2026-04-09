package commands;

import elements.HumanBeing;
import network.Response;
import managers.CollectionManager;
import exceptions.EmptyCollectionException;

/**
 * Команда remove_lower — удаляет все элементы, меньшие заданного.
 * Объект для сравнения берётся из Request.getHumanBeing().
 */
public class RemoveLower extends Command {
    private final CollectionManager collectionManager;

    public RemoveLower(CollectionManager collectionManager) {
        super("remove_lower");
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(String[] args, HumanBeing obj) {
        if (obj == null) {
            return new Response("Ошибка: объект для сравнения не передан", false);
        }
        try {
            collectionManager.removeLower(obj);
            return new Response("Элементы, меньшие заданного, удалены", true);
        } catch (EmptyCollectionException e) {
            return new Response("Ошибка: " + e.getMessage(), false);
        }
    }
}
