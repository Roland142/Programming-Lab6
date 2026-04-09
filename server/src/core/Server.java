package core;

import commands.Save;
import managers.CommandManager;
import network.*;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.channels.*;
import java.util.Iterator;
import java.util.Scanner;
import java.util.Set;
import java.util.logging.Logger;

/**
 * Принимает подключения, читает запросы, возвращает ответы.
 * Использует четыре модуля: AcceptConnection, ReadRequest, ProcessCommand, SendResponse.
 */
public class Server {

    private static final Logger logger = Logger.getLogger("Server");

    private final int port;
    private final CommandManager commandManager;
    private final Save saveCommand;

    public Server(int port, CommandManager commandManager, Save saveCommand) {
        this.port = port;
        this.commandManager = commandManager;
        this.saveCommand = saveCommand;
    }

    public void start() {
        Scanner consoleScanner = new Scanner(System.in);

        try (
            ServerSocketChannel serverChannel = ServerSocketChannel.open();
            Selector selector = Selector.open()
        ) {
            serverChannel.bind(new InetSocketAddress(port));
            serverChannel.configureBlocking(false);
            serverChannel.register(selector, SelectionKey.OP_ACCEPT);

            logger.info("Сервер запущен на порту " + port);
            logger.info("Введите 'save' для сохранения коллекции в файл");

            while (true) {
                handleConsoleInput(consoleScanner);
                handleNetworkEvents(selector);
            }

        } catch (IOException e) {
            logger.severe("Ошибка сервера: " + e.getMessage());
        }
    }

    private void handleConsoleInput(Scanner consoleScanner) throws IOException {
        if (System.in.available() > 0 && consoleScanner.hasNextLine()) {
            String line = consoleScanner.nextLine().trim();
            if (line.equals("save")) {
                logger.info(saveCommand.execute(new String[0], null).getMessage());
            } else {
                logger.warning("Неизвестная команда. Доступна только: save");
            }
        }
    }

    private void handleNetworkEvents(Selector selector) throws IOException {
        selector.selectNow();
        Set<SelectionKey> selectedKeys = selector.selectedKeys();
        Iterator<SelectionKey> iter = selectedKeys.iterator();

        while (iter.hasNext()) {
            SelectionKey key = iter.next();
            iter.remove();

            if (key.isAcceptable()) {
                AcceptConnection.accept(key, selector);          // Модуль 1

            } else if (key.isReadable()) {
                SocketChannel clientChannel = (SocketChannel) key.channel();
                try {
                    Request request = ReadRequest.read(clientChannel);   // Модуль 2
                    if (request == null) continue;

                    String[] args = request.getArgs();
                    String argsStr = (args != null && args.length > 0) ? " " + String.join(" ", args) : "";
                    logger.info("Получена команда: " + request.getCommandName() + argsStr);

                    Response response = ProcessCommand.process(request, commandManager); // Модуль 3
                    SendResponse.send(clientChannel, response);                          // Модуль 4
                    logger.info("Ответ отправлен клиенту");

                } catch (IOException | ClassNotFoundException e) {
                    logger.warning("Клиент отключился: " + e.getMessage());
                    key.cancel();
                    clientChannel.close();
                }
            }
        }
    }
}
