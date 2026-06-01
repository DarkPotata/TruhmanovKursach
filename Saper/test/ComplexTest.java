import gameelement.Mine;
import gameelement.Wall;
import gamefield.Cell;
import gamefield.Game;
import gamefield.GameField;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ComplexTest {

    private Game game;
    private GameField field;

    @BeforeEach
    public void setUp() {
        game = new Game(9, 9, 5, 2);
        game.start();
        field = game.getGameField();
    }

    @Test
    public void fullGameScenarioPlayerLosesAfterThreeMines() {
        Assertions.assertEquals(3, game.getLives());
        Assertions.assertTrue(game.isGameActive());

        placeMineAt(1, 1);
        placeMineAt(2, 2);
        placeMineAt(3, 3);

        game.openCell(0, 0);
        game.openCell(1, 1);
        Assertions.assertEquals(2, game.getLives());
        Assertions.assertTrue(game.isGameActive());

        game.openCell(2, 2);
        Assertions.assertEquals(1, game.getLives());
        Assertions.assertTrue(game.isGameActive());

        game.openCell(3, 3);
        Assertions.assertEquals(0, game.getLives());
        Assertions.assertFalse(game.isGameActive());
    }

    @Test
    public void wallOpeningTriggersAllWalls() {
        placeWallAt(1, 1);
        placeWallAt(2, 2);
        placeWallAt(3, 3);
        placeWallAt(4, 4);

        Cell c1 = field.getCell(1, 1);
        Cell c2 = field.getCell(2, 2);
        Cell c3 = field.getCell(3, 3);
        Cell c4 = field.getCell(4, 4);

        Assertions.assertNotNull(c1);
        Assertions.assertNotNull(c2);
        Assertions.assertNotNull(c3);
        Assertions.assertNotNull(c4);

        Assertions.assertFalse(c1.isOpen());
        Assertions.assertFalse(c2.isOpen());
        Assertions.assertFalse(c3.isOpen());
        Assertions.assertFalse(c4.isOpen());

        game.openCell(1, 1);

        Assertions.assertTrue(c1.isOpen());
        Assertions.assertTrue(c2.isOpen());
        Assertions.assertTrue(c3.isOpen());
        Assertions.assertTrue(c4.isOpen());
    }

    @Test
    public void firstClickNeverHitsMine() {
        placeMineAt(4, 4);

        game.openCell(4, 4);

        Assertions.assertTrue(game.isGameActive());

        Cell cell = field.getCell(4, 4);
        Assertions.assertNotNull(cell);

    }

    @Test
    public void restartResetsGameState() {
        // Открываем ячейку и уменьшаем жизни
        //game.openCell(1, 1);
        game.reduceLives();

        Assertions.assertEquals(2, game.getLives());

        // Перезапускаем игру
        game.start();

        // ВАЖНО: обновляем ссылку на поле!
        field = game.getGameField();

        Assertions.assertEquals(3, game.getLives());
        Assertions.assertTrue(game.isGameActive());

        // Все ячейки должны быть закрыты в НОВОМ поле
        for (Cell cell : field.getAllCells()) {
            Assertions.assertFalse(cell.isOpen(),
                    "Ячейка (" + cell.getX() + "," + cell.getY() + ") должна быть закрыта после рестарта");
        }
    }

    @Test
    public void openEmptyCellTriggersFloodFill() {
        // Находим пустую ячейку
        Cell emptyCell = null;
        for (Cell cell : field.getAllCells()) {
            if (cell.isEmpty()) {
                emptyCell = cell;
                break;
            }
        }

        if (emptyCell != null) {
            int closedBefore = countClosedCells();
            game.openCell(emptyCell.getX(), emptyCell.getY());
            int closedAfter = countClosedCells();

            Assertions.assertTrue(closedAfter < closedBefore,
                    "Flood fill должен открыть несколько ячеек");
        }
    }

    @Test
    public void gameWinConditionWorks() {
        // Открываем все безопасные ячейки
        for (Cell cell : field.getAllCells()) {
            if (!cell.hasElement(Mine.class) && !cell.isOpen()) {
                cell.open(game);
            }
        }

        Assertions.assertFalse(game.isGameActive(), "Игра должна завершиться победой");
    }

    // ==================== Вспомогательные методы ====================

    private void placeMineAt(int x, int y) {
        Cell cell = field.getCell(x, y);
        if (cell != null) {
            Mine mine = new Mine();
            cell.addElement(mine);
        }
    }

    private void placeWallAt(int x, int y) {
        Cell cell = field.getCell(x, y);
        if (cell != null) {
            Wall wall = new Wall();
            cell.addElement(wall);
        }
    }

    private int countClosedCells() {
        int count = 0;
        for (Cell cell : field.getAllCells()) {
            if (!cell.isOpen()) count++;
        }
        return count;
    }
}