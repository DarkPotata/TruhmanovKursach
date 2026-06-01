import gameelement.Mine;
import gamefield.Cell;
import gamefield.Game;
import gamefield.GameField;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class CellTest {

    private GameField field;
    private Game game;

    @BeforeEach
    public void setUp() {
        game = new Game(9, 9, 5, 2);
        game.start();
        field = game.getGameField();
    }

    @Test
    public void newCellIsClosedAndEmpty() {
        Cell c = new Cell(0, 0, field);
        Assertions.assertFalse(c.isOpen());
        Assertions.assertTrue(c.isEmpty());
    }

    @Test
    public void addElementSetsPositionAndAddsToCell() {
        Cell c = new Cell(1, 1, field);
        Mine m = new Mine();
        c.addElement(m);

        Assertions.assertEquals(c, m.getPosition());
        Assertions.assertTrue(c.hasElement(Mine.class));
        Assertions.assertFalse(c.isEmpty());
    }

    @Test
    public void removeElementRemovesItCorrectly() {
        Cell c = new Cell(3, 3, field);
        Mine m = new Mine();
        c.addElement(m);
        c.removeElement(m);

        Assertions.assertFalse(c.hasElement(Mine.class));
        Assertions.assertTrue(c.isEmpty());
    }

    @Test
    public void removeNonExistingElementDoesNothing() {
        Cell c1 = new Cell(1, 1, field);
        Cell c2 = new Cell(2, 2, field);
        Mine m = new Mine();
        c1.addElement(m);

        Assertions.assertDoesNotThrow(() -> c2.removeElement(m));
        Assertions.assertTrue(c1.hasElement(Mine.class));
    }

    @Test
    public void openSetsIsOpenFlag() {
        Cell c = field.getCell(5, 5);
        if (c != null) {
            c.open(game);
            Assertions.assertTrue(c.isOpen());
        }
    }

    @Test
    public void openAlreadyOpenCellDoesNothing() {
        Cell c = field.getCell(6, 6);
        if (c != null) {
            c.open(game);
            c.open(game);
            Assertions.assertTrue(c.isOpen());
        }
    }

    @Test
    public void isEmptyTest() {
        Cell c = new Cell(0, 0, field);
        Assertions.assertTrue(c.isEmpty());

        Mine m = new Mine();
        c.addElement(m);
        Assertions.assertFalse(c.isEmpty());

        c.removeElement(m);
        Assertions.assertTrue(c.isEmpty());
    }

    @Test
    public void hasElementWithTypeTest() {
        Cell c = new Cell(7, 7, field);
        Assertions.assertFalse(c.hasElement(Mine.class));

        Mine m = new Mine();
        c.addElement(m);
        Assertions.assertTrue(c.hasElement(Mine.class));
    }

    @Test
    public void forceOpenReopensCell() {
        Cell c = field.getCell(4, 4);
        if (c != null) {
            c.open(game);
            Assertions.assertTrue(c.isOpen());

            c.forceOpen(game);
            Assertions.assertTrue(c.isOpen());
        }
    }

    @Test
    public void getNeighborsReturnsCorrectCount() {
        Cell c = field.getCell(4, 4);
        if (c != null) {
            Assertions.assertEquals(8, c.getNeighbors().size());
        }
    }

    @Test
    public void getNeighborsCornerCellHasThreeNeighbors() {
        Cell c = field.getCell(0, 0);
        if (c != null) {
            Assertions.assertEquals(3, c.getNeighbors().size());
        }
    }

    @Test
    public void getElementsReturnsUnmodifiableList() {
        Cell c = new Cell(8, 8, field);
        Mine m = new Mine();
        c.addElement(m);

        Assertions.assertThrows(UnsupportedOperationException.class, () -> {
            c.getElements().clear();
        });
    }
}