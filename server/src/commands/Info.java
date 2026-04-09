package commands;

import elements.HumanBeing;
import network.Response;
import managers.CollectionManager;

/** Команда info — возвращает информацию о коллекции (тип, дата, размер). */
public class Info extends Command {
    private final CollectionManager collectionManager;

    public Info(CollectionManager collectionManager) {
        super("info");
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(String[] args, HumanBeing obj) {
        String info = "Тип: " + collectionManager.getCollection().getClass().getName() + "\n" +
                      "Дата инициализации: " + collectionManager.getCreationDate() + "\n" +
                      "Количество элементов: " + collectionManager.getCollection().size();
        return new Response(info, true);
    }
}
