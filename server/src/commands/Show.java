package commands;

import elements.HumanBeing;
import network.Response;
import managers.CollectionManager;

/**
 * Команда show — возвращает все элементы коллекции, отсортированные по имени.
 * Сортировка реализована в CollectionManager.show().
 */
public class Show extends Command {
    private final CollectionManager collectionManager;

    public Show(CollectionManager collectionManager) {
        super("show");
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(String[] args, HumanBeing obj) {
        if (collectionManager.getCollection().isEmpty()) {
            return new Response("Коллекция пуста", true);
        }
        return new Response(collectionManager.show(), true);
    }
}
