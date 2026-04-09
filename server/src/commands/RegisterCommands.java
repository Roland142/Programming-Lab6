package commands;

import managers.CollectionManager;
import managers.CommandManager;
import managers.FileManager;

public class RegisterCommands {

    public static Save register(CommandManager commandManager, CollectionManager collectionManager,
                                FileManager fileManager, String filePath) {
        Save saveCommand = new Save(fileManager, filePath);

        commandManager.addCommand(new ExecuteScript());
        commandManager.addCommand(new Help(commandManager));
        commandManager.addCommand(new Info(collectionManager));
        commandManager.addCommand(new Show(collectionManager));
        commandManager.addCommand(new Insert(collectionManager));
        commandManager.addCommand(new Update(collectionManager));
        commandManager.addCommand(new RemoveKey(collectionManager));
        commandManager.addCommand(new Clear(collectionManager));
        commandManager.addCommand(saveCommand);
        commandManager.addCommand(new RemoveLower(collectionManager));
        commandManager.addCommand(new History(commandManager));
        commandManager.addCommand(new RemoveGreaterKey(collectionManager));
        commandManager.addCommand(new RemoveAllByMinutesOfWaiting(collectionManager));
        commandManager.addCommand(new PrintAscending(collectionManager));
        commandManager.addCommand(new PrintFieldAscendingImpactSpeed(collectionManager));

        return saveCommand;
    }
}
