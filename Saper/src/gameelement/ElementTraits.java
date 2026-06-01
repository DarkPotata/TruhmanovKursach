package gameelement;

/**
 * Неизменяемые свойства (traits), описывающие, как элемент влияет на логику открытия клетки.
 */
public final class ElementTraits {
    private final boolean stopsPropagation;
    private final boolean suppressesMinesAround;

    private ElementTraits(boolean stopsPropagation, boolean suppressesMinesAround) {
        this.stopsPropagation = stopsPropagation;
        this.suppressesMinesAround = suppressesMinesAround;
    }

    public static ElementTraits defaults() {
        return new ElementTraits(false, false);
    }

    public static ElementTraits of(boolean stopsPropagation, boolean suppressesMinesAround) {
        return new ElementTraits(stopsPropagation, suppressesMinesAround);
    }

    public boolean stopsPropagation() {
        return stopsPropagation;
    }

    public boolean suppressesMinesAround() {
        return suppressesMinesAround;
    }
}
