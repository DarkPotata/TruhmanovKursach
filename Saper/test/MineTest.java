import gameelement.Mine;
import gameelement.Wall;
import gamefield.Cell;
import gamefield.Game;
import gamefield.GameField;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

public class MineTest {

    private Game game;
    private GameField field;

    @BeforeEach
    public void setUp() {
        game = new Game(5, 5, 0, 0);
        game.start();
        field = game.getGameField();
    }

    // openCell на мину уменьшает жизни и открывает клетку
    @Test
    public void openCellOnMineDecreasesLivesAndOpensCell() {
        useFirstClick();
        placeMineAt(1, 1);

        game.openCell(1, 1);

        Assertions.assertEquals(2, game.getLives());
        Assertions.assertTrue(game.isGameActive());
        Assertions.assertTrue(field.getCell(1, 1).isOpen());
    }

    // openCell на мину при последней жизни завершает игру
    @Test
    public void openCellOnMineWithLastLifeEndsGame() {
        useFirstClick();
        placeMineAt(1, 1);
        game.openCell(1, 1);
        placeMineAt(2, 2);
        game.openCell(2, 2);

        placeMineAt(3, 3);
        game.openCell(3, 3);

        Assertions.assertEquals(0, game.getLives());
        Assertions.assertFalse(game.isGameActive());
        Assertions.assertFalse(game.isWin());
        Assertions.assertTrue(field.getCell(3, 3).isOpen());
    }

    // setPosition / getPosition
    @Test
    public void setPositionAndGetPositionWork() {
        Mine m = new Mine();
        Cell c = field.getCell(3, 3);
        Assertions.assertNotNull(c);
        Assertions.assertNull(m.getPosition());

        c.addElement(m);
        Assertions.assertEquals(c, m.getPosition());
    }

    private void useFirstClick() {
        Cell cell = field.getCell(0, 0);
        Assertions.assertNotNull(cell);
        for (gameelement.GameElement e : new ArrayList<>(cell.getElements())) {
            cell.removeElement(e);
        }
        cell.addElement(new Wall());
        game.openCell(0, 0);
    }

    private void placeMineAt(int x, int y) {
        Cell cell = field.getCell(x, y);
        Assertions.assertNotNull(cell);
        for (gameelement.GameElement e : new ArrayList<>(cell.getElements())) {
            cell.removeElement(e);
        }
        cell.addElement(new Mine());
    }
}
