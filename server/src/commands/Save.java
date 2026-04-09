package commands;

import elements.HumanBeing;
import network.Response;
import managers.FileManager;
import exceptions.AccessToFileException;

/** Команда save — сохраняет коллекцию в файл. Доступна только серверу, клиент отправить её не может. */
public class Save extends Command {
    private final FileManager fileManager;
    private final String filePath;

    public Save(FileManager fileManager, String filePath) {
        super("save");
        this.fileManager = fileManager;
        this.filePath = filePath;
    }

    @Override
    public Response execute(String[] args, HumanBeing obj) {
        try {
            fileManager.saveObjects(filePath);
            return new Response("Коллекция сохранена в файл: " + filePath, true);
        } catch (AccessToFileException e) {
            return new Response("Ошибка сохранения: " + e.getMessage(), false);
        }
    }
}
