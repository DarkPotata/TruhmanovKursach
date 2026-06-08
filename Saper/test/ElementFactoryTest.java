import gameelement.GameElement;
import gameelement.Box;
import gameelement.Mine;
import gameelement.Wall;
import minesweeper.ElementFactory;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ElementFactoryTest {

    private ElementFactory factory;

    @BeforeEach
    public void setUp() {
        factory = new ElementFactory();
    }

    // createElement("mine") возвращает Mine
    @Test
    public void createMineReturnsMineObject() {
        GameElement element = factory.createElement("mine");

        Assertions.assertNotNull(element);
        Assertions.assertTrue(element instanceof Mine);
    }

    // createElement("wall") возвращает Wall
    @Test
    public void createWallReturnsWallObject() {
        GameElement element = factory.createElement("wall");

        Assertions.assertNotNull(element);
        Assertions.assertTrue(element instanceof Wall);
    }

    // createElement("box") возвращает Box
    @Test
    public void createBoxReturnsBoxObject() {
        GameElement element = factory.createElement("box");

        Assertions.assertNotNull(element);
        Assertions.assertTrue(element instanceof Box);
    }

    // createElement() не чувствителен к регистру
    @Test
    public void createElementIsCaseInsensitive() {
        Assertions.assertTrue(factory.createElement("MINE") instanceof Mine);
        Assertions.assertTrue(factory.createElement("Mine") instanceof Mine);
        Assertions.assertTrue(factory.createElement("WALL") instanceof Wall);
        Assertions.assertTrue(factory.createElement("Wall") instanceof Wall);
    }

    // Неизвестный тип вызывает IllegalArgumentException
    @Test
    public void createUnknownTypeThrowsException() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            factory.createElement("unknown");
        });

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            factory.createElement("");
        });
    }
}
