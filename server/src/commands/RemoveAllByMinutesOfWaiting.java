package commands;

import elements.HumanBeing;
import network.Response;
import managers.CollectionManager;
import exceptions.EmptyCollectionException;

/** Команда remove_all_by_minutes_of_waiting {minutes} — удаляет все элементы с заданным minutesOfWaiting. */
public class RemoveAllByMinutesOfWaiting extends Command {
    private final CollectionManager collectionManager;

    public RemoveAllByMinutesOfWaiting(CollectionManager collectionManager) {
        super("remove_all_by_minutes_of_waiting");
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(String[] args, HumanBeing obj) {
        if (args == null || args.length == 0) {
            return new Response("Ошибка: укажите значение. Использование: remove_all_by_minutes_of_waiting {minutes}", false);
        }
        try {
            int minutes = Integer.parseInt(args[0]);
            collectionManager.removeAllByMinutesOfWaiting(minutes);
            return new Response("Элементы с minutesOfWaiting=" + minutes + " удалены", true);
        } catch (NumberFormatException e) {
            return new Response("Ошибка: значение должно быть числом типа int", false);
        } catch (EmptyCollectionException e) {
            return new Response("Ошибка: " + e.getMessage(), false);
        }
    }
}
