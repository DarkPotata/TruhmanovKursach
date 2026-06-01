package minesweeper;

import gameelement.*;

import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public class ElementFactory {
    private final Map<String, Supplier<? extends GameElement>> creators = new ConcurrentHashMap<>();

    public ElementFactory() {
        // Базовая регистрация. Новые элементы можно регистрировать снаружи.
        register("mine", Mine::new);
        register("wall", Wall::new);
    }

    public void register(String type, Supplier<? extends GameElement> creator) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(creator, "creator");
        String key = normalize(type);
        if (key.isEmpty()) throw new IllegalArgumentException("Unknown element type: " + type);
        creators.put(key, creator);
    }

    public GameElement createElement(String type) {
        String key = normalize(type);
        Supplier<? extends GameElement> creator = creators.get(key);
        if (creator == null) throw new IllegalArgumentException("Unknown element type: " + type);
        return creator.get();
    }

    private static String normalize(String type) {
        if (type == null) return "";
        return type.trim().toLowerCase(Locale.ROOT);
    }
}