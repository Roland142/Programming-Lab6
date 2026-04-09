package commands;

import elements.HumanBeing;
import network.Response;
import managers.CollectionManager;
import exceptions.EmptyCollectionException;

/** Команда print_field_ascending_impact_speed — выводит значения impactSpeed в порядке возрастания. */
public class PrintFieldAscendingImpactSpeed extends Command {
    private final CollectionManager collectionManager;

    public PrintFieldAscendingImpactSpeed(CollectionManager collectionManager) {
        super("print_field_ascending_impact_speed");
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(String[] args, HumanBeing obj) {
        try {
            return new Response(collectionManager.printFieldAscendingImpactSpeed(), true);
        } catch (EmptyCollectionException e) {
            return new Response("Ошибка: " + e.getMessage(), false);
        }
    }
}
