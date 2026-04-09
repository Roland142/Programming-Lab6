import core.Server;
import managers.CollectionManager;
import managers.CommandManager;
import managers.FileManager;
import commands.*;
import exceptions.AccessToFileException;
import exceptions.InvalidDataException;

import java.io.IOException;
import java.util.logging.Logger;
import java.util.logging.ConsoleHandler;
import java.util.logging.SimpleFormatter;
import java.util.logging.Level;

public class Main {

    private static final int PORT = 1111;
    private static final Logger logger = Logger.getLogger("Server");

    public static void main(String[] args) {
        setupLogger();

        if (args.length == 0) {
            logger.severe("Укажите путь к файлу коллекции как аргумент запуска");
            return;
        }
        String filePath = args[0];

        CollectionManager collectionManager = new CollectionManager();
        FileManager fileManager = new FileManager(collectionManager);
        CommandManager commandManager = new CommandManager();

        try {
            fileManager.addFromFile(filePath);
            collectionManager.update_ID();
            logger.info("Коллекция успешно загружена из файла: " + filePath);
        } catch (AccessToFileException | InvalidDataException e) {
            logger.severe("Ошибка при загрузке файла: " + e.getMessage());
            return;
        } catch (IOException e) {
            logger.severe("Ошибка чтения файла: " + e.getMessage());
            return;
        }

        Save saveCommand = RegisterCommands.register(commandManager, collectionManager, fileManager, filePath);

        logger.info("Зарегистрировано команд: " + commandManager.getCommands().size());

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.info("Сервер завершает работу. Сохраняю коллекцию...");
            saveCommand.execute(new String[0], null);
            logger.info("Коллекция сохранена.");
        }));

        new Server(PORT, commandManager, saveCommand).start();
    }

    private static void setupLogger() {
        Logger rootLogger = Logger.getLogger("Server");
        rootLogger.setUseParentHandlers(false);
        ConsoleHandler handler = new ConsoleHandler();
        handler.setFormatter(new SimpleFormatter());
        handler.setLevel(Level.ALL);
        rootLogger.addHandler(handler);
        rootLogger.setLevel(Level.ALL);
    }
}
