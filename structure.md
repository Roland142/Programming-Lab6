# Структура проекта Lab6

## Три модуля

```
Lab6/
├── common/   — общие классы (клиент + сервер)
├── client/   — клиентское приложение
└── server/   — серверное приложение
```

---

## COMMON

Классы, которые компилируются и в клиент, и в сервер.

```
common/src/
├── elements/
│   ├── HumanBeing.java     — основная модель данных (Serializable, Comparable по name)
│   ├── Coordinates.java    — координаты (x > -975, не null)
│   ├── Car.java            — машина (name может быть null)
│   └── Mood.java           — enum: SADNESS, GLOOM, APATHY, CALM
├── exceptions/
│   ├── InvalidDataException.java
│   ├── EmptyCollectionException.java
│   └── AccessToFileException.java
├── interfaces/
│   ├── Reader.java         — интерфейс nextLine() (для консоли и скрипта)
│   └── Executor.java
└── network/
    ├── Request.java        — объект запроса клиент → сервер (Serializable)
    └── Response.java       — объект ответа сервер → клиент (Serializable)
```

**Request** содержит: `commandName`, `args` (String[]), `HumanBeing` (может быть null).
**Response** содержит: `message`, `success`.

---

## SERVER

### Точка входа

**Main.java** (дефолтный пакет):
1. Настраивает `Logger`
2. Читает путь к CSV из аргументов командной строки
3. Загружает коллекцию через `FileManager`
4. Регистрирует все команды через `RegisterCommands.register()`
5. Добавляет shutdown hook — автосохранение при выходе
6. Запускает `Server`

### Пакеты

```
server/src/
├── Main.java
├── core/
│   └── Server.java
├── network/
│   ├── AcceptConnection.java
│   ├── ReadRequest.java
│   ├── ProcessCommand.java
│   └── SendResponse.java
├── commands/
│   ├── Command.java           — абстрактный базовый класс
│   ├── RegisterCommands.java  — регистрация всех команд
│   ├── Help.java
│   ├── Info.java
│   ├── Show.java
│   ├── Insert.java
│   ├── Update.java
│   ├── RemoveKey.java
│   ├── Clear.java
│   ├── Save.java              — только для сервера
│   ├── ExecuteScript.java
│   ├── RemoveLower.java
│   ├── History.java
│   ├── RemoveGreaterKey.java
│   ├── RemoveAllByMinutesOfWaiting.java
│   ├── PrintAscending.java
│   └── PrintFieldAscendingImpactSpeed.java
└── managers/
    ├── CollectionManager.java — хранит TreeMap<Long, HumanBeing>
    ├── CommandManager.java    — HashMap команд + история (ArrayDeque)
    └── FileManager.java       — чтение/запись CSV (Scanner + PrintWriter)
```

### Цикл работы сервера (Server.java)

```
while (true) {
    1. handleConsoleInput()   — читает "save" из консоли сервера
    2. handleNetworkEvents()  — Selector.selectNow()
        ├── OP_ACCEPT  → AcceptConnection.accept()   (Модуль 1)
        └── OP_READ    → ReadRequest.read()          (Модуль 2)
                       → ProcessCommand.process()    (Модуль 3)
                       → SendResponse.send()         (Модуль 4)
}
```

- **AcceptConnection** — принимает TCP-подключение, регистрирует канал в Selector с OP_READ
- **ReadRequest** — читает байты в цикле (5с таймаут), десериализует `Request`
- **ProcessCommand** — передаёт команду в `CommandManager`, получает `Response`
- **SendResponse** — сериализует `Response`, записывает в канал в цикле (пока `hasRemaining()`)

### CollectionManager

Хранит `TreeMap<Long, HumanBeing>`. Все операции — через Stream API:
- `show()` — сортировка по имени
- `printAscending()` — сортировка по `compareTo` (имя, потом id)
- `printFieldAscendingImpactSpeed()` — сортировка по impactSpeed
- `removeLower()`, `removeGreaterKey()`, `removeAllByMinutesOfWaiting()` — через `removeIf`

### CommandManager

- `HashMap<String, Command>` — реестр команд
- `ArrayDeque<String>` — история последних 12 команд
- Запись в историю происходит **только после успешного выполнения** (`response.isSuccess()`)

---

## CLIENT

### Точка входа

**Main.java** → создаёт `Client` → вызывает `start()`

### Пакеты

```
client/src/
├── Main.java
├── core/
│   ├── Client.java        — главный цикл
│   └── Connection.java    — подключение и переподключение
├── command/
│   ├── interfaces/
│   │   └── ClientCommand.java      — интерфейс buildRequest()
│   ├── exceptions/
│   │   └── ExitCommandException.java
│   ├── types/
│   │   ├── ClientCommandType.java  — enum всех команд с CommandAction
│   │   └── CommandAction.java      — enum типов действий
│   ├── handlers/
│   │   ├── SendCommand.java
│   │   ├── SendWithArgCommand.java
│   │   ├── SendWithObjectCommand.java
│   │   ├── BlockedCommand.java
│   │   └── ScriptCommand.java
│   ├── CommandFactory.java   — Map<CommandAction, ClientCommand>
│   ├── CommandParser.java    — парсинг строки → Request
│   ├── CommandReader.java    — чтение из консоли или скрипта
│   └── ScriptHandler.java    — обработка execute_script
├── input/
│   └── HumanBeingInput.java  — запускает HumanBeingBuilder
├── builders/
│   ├── Builder.java
│   ├── HumanBeingBuilder.java
│   ├── CoordinatesBuilder.java
│   ├── CarBuilder.java
│   └── MoodBuilder.java
├── managers/
│   ├── UserScanner.java
│   ├── ManualInput.java
│   ├── FileMod.java
│   └── ScriptExecutorManager.java
└── network/
    ├── RequestSender.java
    └── ResponseReceiver.java
```

### Цикл работы клиента (Client.java)

```
while (true) {
    line = CommandReader.readLine()         // консоль или скрипт
    → CommandParser.parse(line)
        → ClientCommandType.fromString()   // строка → enum
        → если EXIT: throw ExitCommandException → break
        → если null: "неизвестная команда" → continue
        → CommandFactory.getCommand(type)  // enum → ClientCommand по CommandAction
        → command.buildRequest()           // строит Request
    → Client.sendToServer(request)
        → RequestSender.send()
        → ResponseReceiver.receive()
        → если null: переподключение → повторная попытка
    → System.out.println(response.getMessage())
}
```

### CommandAction — типы действий команд

| CommandAction        | Что делает                               | Команды                             |
|----------------------|------------------------------------------|-------------------------------------|
| SEND                 | Отправляет Request без доп. данных       | help, info, show, clear, history... |
| SEND_WITH_ARG        | Проверяет что args не пуст, отправляет   | remove_key, remove_greater_key...   |
| SEND_WITH_OBJECT     | Запрашивает HumanBeing, отправляет       | remove_lower                        |
| SEND_WITH_OBJ_AND_ARG| Проверяет args + запрашивает HumanBeing  | insert, update                      |
| BLOCKED              | Выводит ошибку, ничего не отправляет     | save                                |
| SCRIPT               | Открывает файл скрипта + отправляет      | execute_script                      |

### Переподключение при недоступности сервера

```
sendToServer(request):
    1. RequestSender.send() + ResponseReceiver.receive()
    2. если null → "Соединение потеряно. Переподключение..."
    3. Connection.reconnect() — 3 попытки с задержкой 2с
    4. если reconnect успешен → повторная отправка
    5. если нет → "Сервер недоступен."
```

---

## Сетевое взаимодействие

```
Клиент                              Сервер
──────────────────────────────────────────────────────
SocketChannel (non-blocking)        ServerSocketChannel (non-blocking)
    │                                       │
    │  serialize(Request)                   │
    ├──────────────────────────────────────►│
    │                                       ├── ReadRequest.read()
    │                                       ├── ProcessCommand.process()
    │                                       ├── SendResponse.send()
    │◄──────────────────────────────────────┤
    │  deserialize(Response)                │
```

- Протокол: **TCP**
- Сервер: потоки ввода-вывода (`ObjectOutputStream` / `ObjectInputStream`)
- Клиент: `SocketChannel` в неблокирующем режиме
- Сериализация: Java Object Serialization (`Serializable`)
- Оба конца читают данные в цикле с таймаутом 5 секунд

---

## Логирование (только сервер)

Используется `java.util.logging`. Логгер с именем `"Server"` настроен в `Main.setupLogger()`.

| Уровень   | Где                    | Когда                                       |
|-----------|------------------------|---------------------------------------------|
| INFO      | Main                   | загрузка коллекции, кол-во команд           |
| INFO      | Server                 | старт, получена команда, ответ отправлен    |
| INFO      | AcceptConnection       | новый клиент подключился                    |
| INFO      | Server (shutdown hook) | сохранение коллекции при выходе             |
| WARNING   | Server                 | клиент отключился, неизвестная команда      |
| SEVERE    | Main                   | ошибки запуска и загрузки файла             |
