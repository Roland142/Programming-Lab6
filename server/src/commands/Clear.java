package commands;

import elements.HumanBeing;
import network.Response;
import managers.CollectionManager;

/** Команда clear — очищает коллекцию. */
public class Clear extends Command {
    private final CollectionManager collectionManager;

    public Clear(CollectionManager collectionManager) {
        super("clear");
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(String[] args, HumanBeing obj) {
        collectionManager.clear();
        return new Response("Коллекция очищена", true);
    }
}
