package managers;

import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import exceptions.EmptyCollectionException;
import exceptions.InvalidDataException;
import elements.*;
import java.time.LocalDate;

/**
 * Менеджер коллекции элементов HumanBeing.
 * Хранит данные в TreeMap (ключ — long, значение — HumanBeing).
 * Все операции обработки коллекции реализованы через Stream API.
 */
public class CollectionManager {
    private TreeMap<Long, HumanBeing> collection = new TreeMap<>();
    private final LocalDate creationDate;

    public CollectionManager() {
        this.creationDate = LocalDate.now();
    }

    public TreeMap<Long, HumanBeing> getCollection() {
        return this.collection;
    }

    public LocalDate getCreationDate() {
        return creationDate;
    }

    public void addElement(HumanBeing hb) {
        collection.put(hb.getId(), hb);
    }

    public void insert(long key, HumanBeing hb) {
        collection.put(key, hb);
    }

    public void update(long id, HumanBeing newHb) throws EmptyCollectionException, InvalidDataException {
        if (collection.isEmpty()) throw new EmptyCollectionException();
        Map.Entry<Long, HumanBeing> entry = collection.entrySet().stream()
                .filter(e -> e.getValue().getId() == id)
                .findFirst()
                .orElse(null);
        if (entry != null) {
            newHb.setId(id);
            newHb.setCreationDate(entry.getValue().getCreationDate());
            collection.put(entry.getKey(), newHb);
        }
    }

    public void removeKey(long key) throws EmptyCollectionException {
        if (collection.isEmpty()) throw new EmptyCollectionException();
        collection.remove(key);
    }

    public void clear() {
        collection.clear();
    }

    public void removeLower(HumanBeing hb) throws EmptyCollectionException {
        if (collection.isEmpty()) throw new EmptyCollectionException();
        collection.entrySet().removeIf(e -> e.getValue().compareTo(hb) < 0);
    }

    public void removeGreaterKey(long akey) throws EmptyCollectionException {
        if (collection.isEmpty()) throw new EmptyCollectionException();
        collection.entrySet().removeIf(e -> e.getKey() > akey);
    }

    public void removeAllByMinutesOfWaiting(int minutes) throws EmptyCollectionException {
        if (collection.isEmpty()) throw new EmptyCollectionException();
        collection.entrySet().removeIf(e -> e.getValue().getMinutesOfWaiting() == minutes);
    }

    public String show() {
        if (collection.isEmpty()) return "Коллекция пуста";
        return collection.values().stream()
                .sorted(Comparator.comparing(HumanBeing::getName))
                .map(HumanBeing::toString)
                .collect(Collectors.joining("\n-----\n"));
    }

    public String printAscending() throws EmptyCollectionException {
        if (collection.isEmpty()) throw new EmptyCollectionException();
        return collection.values().stream()
                .sorted()
                .map(HumanBeing::toString)
                .collect(Collectors.joining("\n-----\n"));
    }

    public String printFieldAscendingImpactSpeed() throws EmptyCollectionException {
        if (collection.isEmpty()) throw new EmptyCollectionException();
        return collection.values().stream()
                .mapToDouble(HumanBeing::getImpactSpeed)
                .sorted()
                .mapToObj(Double::toString)
                .collect(Collectors.joining("\n"));
    }

    public void update_ID() {
        long maxId = collection.values().stream()
                .mapToLong(HumanBeing::getId)
                .max()
                .orElse(0);
        HumanBeing.updateID(maxId);
    }

    public boolean isIDUsed(long id) {
        return collection.values().stream()
                .anyMatch(hb -> hb.getId() == id);
    }
}
