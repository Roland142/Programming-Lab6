package network;

import java.io.IOException;
import java.nio.channels.*;
import java.util.logging.Logger;

/** Модуль 1 — приём новых подключений от клиентов. */
public class AcceptConnection {

    private static final Logger logger = Logger.getLogger("Server");

    public static void accept(SelectionKey key, Selector selector) throws IOException {
        ServerSocketChannel serverChannel = (ServerSocketChannel) key.channel();
        SocketChannel clientChannel = serverChannel.accept();
        if (clientChannel != null) {
            clientChannel.configureBlocking(false);
            clientChannel.register(selector, SelectionKey.OP_READ);
            logger.info("Новый клиент подключился: " + clientChannel.getRemoteAddress());
        }
    }
}
