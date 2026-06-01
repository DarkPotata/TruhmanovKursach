package gameelement;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Центральный реестр свойств (traits) элементов.
 */
public final class ElementTraitsRegistry {
    private static final Map<Class<? extends GameElement>, ElementTraits> TRAITS = new ConcurrentHashMap<>();

    private ElementTraitsRegistry() {}

    public static void register(Class<? extends GameElement> elementClass, ElementTraits traits) {
        Objects.requireNonNull(elementClass, "elementClass");
        Objects.requireNonNull(traits, "traits");
        TRAITS.put(elementClass, traits);
    }

    public static ElementTraits traitsFor(GameElement element) {
        if (element == null) return ElementTraits.defaults();
        ElementTraits direct = TRAITS.get(element.getClass());
        return direct != null ? direct : ElementTraits.defaults();
    }

    public static boolean anyStopsPropagation(List<GameElement> elements) {
        if (elements == null || elements.isEmpty()) return false;
        for (GameElement e : elements) {
            if (traitsFor(e).stopsPropagation()) return true;
        }
        return false;
    }

    public static boolean anySuppressesMinesAround(List<GameElement> elements) {
        if (elements == null || elements.isEmpty()) return false;
        for (GameElement e : elements) {
            if (traitsFor(e).suppressesMinesAround()) return true;
        }
        return false;
    }
}
