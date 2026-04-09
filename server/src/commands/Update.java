package commands;

import elements.HumanBeing;
import network.Response;
import managers.CollectionManager;
import exceptions.EmptyCollectionException;
import exceptions.InvalidDataException;

/**
 * Команда update {id} — обновляет элемент с заданным id.
 * Новые данные берутся из Request.getHumanBeing().
 */
public class Update extends Command {
    private final CollectionManager collectionManager;

    public Update(CollectionManager collectionManager) {
        super("update");
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(String[] args, HumanBeing obj) {
        if (args == null || args.length == 0) {
            return new Response("Ошибка: укажите id. Использование: update {id}", false);
        }
        if (obj == null) {
            return new Response("Ошибка: объект HumanBeing не передан", false);
        }
        try {
            long id = Long.parseLong(args[0]);
            collectionManager.update(id, obj);
            return new Response("Элемент с id=" + id + " успешно обновлён", true);
        } catch (NumberFormatException e) {
            return new Response("Ошибка: id должен быть числом типа long", false);
        } catch (EmptyCollectionException e) {
            return new Response("Ошибка: " + e.getMessage(), false);
        } catch (InvalidDataException e) {
            return new Response("Ошибка данных: " + e.getMessage(), false);
        }
    }
}
