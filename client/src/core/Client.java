package core;

import command.CommandParser;
import command.CommandReader;
import command.exceptions.ExitCommandException;
import network.*;

import java.io.IOException;
import java.nio.channels.SocketChannel;

/** Клиентское приложение: читает команды, отправляет на сервер, выводит ответ. */
public class Client {

    private final CommandReader reader = new CommandReader();
    private final CommandParser parser = new CommandParser();
    private SocketChannel channel;

    public void start() {
        channel = Connection.connect();
        if (channel == null) {
            System.out.println("Не удалось подключиться к серверу");
            return;
        }
        System.out.println("Подключено к localhost:" + Connection.getPort());

        while (true) {
            String line = reader.readLine();
            if (line == null) break;
            if (line.isBlank()) continue;

            try {
                Request request = parser.parse(line);
                if (request == null) continue;

                Response response = sendToServer(request);
                if (response != null && !response.getMessage().isEmpty()) {
                    System.out.println(response.getMessage());
                }
            } catch (ExitCommandException e) {
                break;
            }
        }

        closeChannel();
    }

    private Response sendToServer(Request request) {
        Response response = null;
        if (RequestSender.send(channel, request)) {
            response = ResponseReceiver.receive(channel);
        }
        if (response == null) {
            System.out.println("Соединение потеряно. Переподключение...");
            closeChannel();
            channel = Connection.reconnect();
            if (channel == null) {
                System.out.println("Сервер недоступен.");
                return null;
            }
            if (RequestSender.send(channel, request)) {
                response = ResponseReceiver.receive(channel);
            }
        }
        return response;
    }

    private void closeChannel() {
        try { if (channel != null) channel.close(); } catch (IOException ignored) {}
    }
}
