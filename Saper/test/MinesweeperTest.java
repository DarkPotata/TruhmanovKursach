import gameelement.Mine;
import gameelement.Wall;
import gamefield.Cell;
import gamefield.Game;
import gamefield.GameField;
import minesweeper.ElementFactory;
import minesweeper.Minesweeper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MinesweeperTest {

    private Minesweeper minesweeper;
    private GameField field;
    private Game game;

    @BeforeEach
    public void setUp() {
        game = new Game(9, 9, 5, 2);
        game.start();
        field = game.getGameField();

        ElementFactory factory = new ElementFactory();
        minesweeper = new Minesweeper(9, 9, 5, 2, factory);
        minesweeper.setField(field);
    }

    // startEquipMines() не бросает исключение
    @Test
    public void startEquipMinesDoesNotThrowException() {
        Assertions.assertDoesNotThrow(() -> minesweeper.startEquipMines());
    }

    // startEquipMines() размещает нужное количество мин и стен
    @Test
    public void startEquipMinesPlacesCorrectNumberOfElements() {
        minesweeper.startEquipMines();

        int mineCount = 0;
        int wallCount = 0;

        for (Cell cell : field.getAllCells()) {
            if (cell.hasElement(Mine.class)) mineCount++;
            if (cell.hasElement(Wall.class)) wallCount++;
        }

        Assertions.assertEquals(10, mineCount);
        Assertions.assertEquals(4, wallCount);
    }

    // moveMineFromCell() переносит мину в другую клетку, общее число мин не меняется
    @Test
    public void moveMineFromCellMovesMineToAnotherCell() {
        minesweeper.startEquipMines();

        Cell cellWithMine = null;
        for (Cell cell : field.getAllCells()) {
            if (cell.hasElement(Mine.class)) {
                cellWithMine = cell;
                break;
            }
        }

        Assertions.assertNotNull(cellWithMine);
        Assertions.assertTrue(cellWithMine.hasElement(Mine.class));

        minesweeper.moveMineFromCell(cellWithMine);

        int mineCount = 0;
        for (Cell cell : field.getAllCells()) {
            if (cell.hasElement(Mine.class)) mineCount++;
        }
        Assertions.assertEquals(10, mineCount);
    }

    // getWidth() / getHeight() возвращают размеры поля
    @Test
    public void getWidthAndHeightReturnCorrectValues() {
        Assertions.assertEquals(9, minesweeper.getWidth());
        Assertions.assertEquals(9, minesweeper.getHeight());
    }
}
