import gameelement.Mine;
import gameelement.Wall;
import gamefield.Cell;
import gamefield.Game;
import gamefield.GameField;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

public class ComplexTest {

    private Game game;
    private GameField field;

    @BeforeEach
    public void setUp() {
        game = new Game(5, 5, 0, 0);
        game.start();
        field = game.getGameField();
    }

    // Открытие одной стены открывает все стены на поле
    @Test
    public void wallOpeningTriggersAllWalls() {
        useFirstClick();
        placeWallAt(1, 1);
        placeWallAt(2, 2);
        placeWallAt(3, 3);
        placeWallAt(4, 4);

        assertAllWallsClosed(1, 1, 2, 2, 3, 3, 4, 4);

        game.openCell(1, 1);

        assertCellOpen(1, 1);
        assertCellOpen(2, 2);
        assertCellOpen(3, 3);
        assertCellOpen(4, 4);
        Assertions.assertEquals(3, game.getLives());
        Assertions.assertTrue(game.isGameActive());
    }

    // Первый клик безопасен: мина переносится, игра остаётся активной
    @Test
    public void firstClickNeverHitsMine() {
        Game testGame = new Game(9, 9, 20, 4);
        testGame.start();
        GameField testField = testGame.getGameField();
        Cell target = testField.getCell(4, 4);
        Assertions.assertNotNull(target);
        clearCell(target);
        target.addElement(new Mine());

        testGame.openCell(4, 4);

        Assertions.assertEquals(3, testGame.getLives());
        Assertions.assertFalse(target.hasElement(Mine.class));
        Assertions.assertTrue(target.isOpen());
        Assertions.assertTrue(testGame.isGameActive());
    }

    // start() сбрасывает жизни и закрывает все клетки
    @Test
    public void restartResetsGameState() {
        useFirstClick();
        placeMineAt(2, 2);
        game.openCell(2, 2);
        Assertions.assertEquals(2, game.getLives());
        Assertions.assertTrue(field.getCell(2, 2).isOpen());

        game.start();
        field = game.getGameField();

        Assertions.assertEquals(3, game.getLives());
        Assertions.assertTrue(game.isGameActive());
        for (Cell cell : field.getAllCells()) {
            Assertions.assertFalse(cell.isOpen(),
                    "Ячейка (" + cell.getX() + "," + cell.getY() + ") должна быть закрыта после рестарта");
        }
    }

    // Открытие всех безопасных клеток завершает игру победой
    @Test
    public void gameWinConditionWorks() {
        useFirstClick();

        for (Cell cell : field.getAllCells()) {
            if (!cell.hasElement(Mine.class) && !cell.isOpen()) {
                game.openCell(cell.getX(), cell.getY());
            }
        }

        Assertions.assertFalse(game.isGameActive(), "Игра должна завершиться победой");
        Assertions.assertTrue(game.isWin());
        Assertions.assertEquals(3, game.getLives());
    }

    // Сценарий с минами: состояние проверяется после каждого openCell
    @Test
    public void multiStepMineScenarioStateAfterEachOpenCell() {
        useFirstClick();

        placeMineAt(1, 1);
        game.openCell(1, 1);
        Assertions.assertEquals(2, game.getLives());
        Assertions.assertTrue(game.isGameActive());
        Assertions.assertTrue(field.getCell(1, 1).isOpen());

        placeMineAt(3, 3);
        game.openCell(3, 3);
        Assertions.assertEquals(1, game.getLives());
        Assertions.assertTrue(game.isGameActive());
        Assertions.assertTrue(field.getCell(3, 3).isOpen());

        placeMineAt(4, 4);
        game.openCell(4, 4);
        Assertions.assertEquals(0, game.getLives());
        Assertions.assertFalse(game.isGameActive());
        Assertions.assertFalse(game.isWin());
        Assertions.assertTrue(field.getCell(4, 4).isOpen());
    }

    private void useFirstClick() {
        placeWallAt(0, 0);
        game.openCell(0, 0);
    }

    private void assertCellOpen(int x, int y) {
        Cell cell = field.getCell(x, y);
        Assertions.assertNotNull(cell);
        Assertions.assertTrue(cell.isOpen());
    }

    private void assertAllWallsClosed(int... coords) {
        for (int i = 0; i < coords.length; i += 2) {
            Cell c = field.getCell(coords[i], coords[i + 1]);
            Assertions.assertNotNull(c);
            Assertions.assertFalse(c.isOpen());
        }
    }

    private int countClosedCells() {
        return countClosedCells(field);
    }

    private static int countClosedCells(GameField f) {
        int count = 0;
        for (Cell cell : f.getAllCells()) {
            if (!cell.isOpen()) count++;
        }
        return count;
    }

    private static void consumeFirstClickOn(Game g, GameField f) {
        Cell cell = f.getCell(0, 0);
        Assertions.assertNotNull(cell);
        for (gameelement.GameElement e : new ArrayList<>(cell.getElements())) {
            cell.removeElement(e);
        }
        cell.addElement(new Wall());
        g.openCell(0, 0);
    }

    private void placeMineAt(int x, int y) {
        Cell cell = field.getCell(x, y);
        if (cell != null) {
            clearCell(cell);
            cell.addElement(new Mine());
        }
    }

    private void placeWallAt(int x, int y) {
        Cell cell = field.getCell(x, y);
        if (cell != null) {
            for (gameelement.GameElement e : new ArrayList<>(cell.getElements())) {
                if (e instanceof Wall) cell.removeElement(e);
            }
            cell.addElement(new Wall());
        }
    }

    private void clearCell(Cell cell) {
        for (gameelement.GameElement e : new ArrayList<>(cell.getElements())) {
            cell.removeElement(e);
        }
    }
}
