package commands;

import elements.HumanBeing;
import network.Response;
import managers.CollectionManager;

import java.util.stream.Collectors;

/** Команда print_ascending — выводит элементы в порядке возрастания (по Comparable: сначала имя, потом id). */
public class PrintAscending extends Command {
    private final CollectionManager collectionManager;

    public PrintAscending(CollectionManager collectionManager) {
        super("print_ascending");
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(String[] args, HumanBeing obj) {
        if (collectionManager.getCollection().isEmpty()) {
            return new Response("Коллекция пуста", true);
        }
        String result = collectionManager.getCollection().values().stream()
                .sorted()
                .map(HumanBeing::toString)
                .collect(Collectors.joining("\n---\n"));
        return new Response(result, true);
    }
}
