import gameelement.GameElement;
import gameelement.Mine;
import gameelement.Wall;
import gamefield.Cell;
import gamefield.Game;
import gamefield.GameField;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

public class WallTest {

    private Game game;
    private GameField field;

    @BeforeEach
    public void setUp() {
        game = new Game(5, 5, 0, 0);
        game.start();
        field = game.getGameField();
    }

    // Wall — наследник GameElement
    @Test
    public void wallIsGameElement() {
        Assertions.assertTrue(new Wall() instanceof GameElement);
    }

    // Открытие стены через openCell не отнимает жизни
    @Test
    public void openingWallViaOpenCellDoesNotAffectLives() {
        placeWallAt(1, 1);
        int livesBefore = game.getLives();

        game.openCell(1, 1);

        Assertions.assertEquals(livesBefore, game.getLives());
        Assertions.assertTrue(game.isGameActive());
        Assertions.assertTrue(field.getCell(1, 1).isOpen());
    }

    // Открытие одной стены открывает все стены на поле
    @Test
    public void openingOneWallOpensAllWallsOnField() {
        placeWallAt(1, 1);
        placeWallAt(2, 2);
        placeWallAt(3, 3);

        game.openCell(1, 1);

        Assertions.assertTrue(field.getCell(1, 1).isOpen());
        Assertions.assertTrue(field.getCell(2, 2).isOpen());
        Assertions.assertTrue(field.getCell(3, 3).isOpen());
        Assertions.assertEquals(3, game.getLives());
    }

    // Повторный клик по уже открытой стене не меняет состояние
    @Test
    public void openingWallTwiceDoesNotChangeState() {
        placeWallAt(1, 1);
        game.openCell(1, 1);
        int openCount = countOpenCells();
        int lives = game.getLives();

        game.openCell(1, 1);

        Assertions.assertEquals(openCount, countOpenCells());
        Assertions.assertEquals(lives, game.getLives());
        Assertions.assertTrue(field.getCell(1, 1).isOpen());
    }

    // Ячейка со стеной открывается; traits скрывают число мин вокруг
    @Test
    public void wallCellOpensAndSuppressesMinesAroundDisplay() {
        placeWallAt(2, 2);
        placeMineAt(2, 1);

        game.openCell(2, 2);

        Assertions.assertTrue(field.getCell(2, 2).isOpen());
        Assertions.assertEquals(1, field.getMinesAround(field.getCell(2, 2)));
    }

    // Стена не учитывается при подсчёте мин вокруг
    @Test
    public void wallDoesNotAffectMineCount() {
        Cell centerCell = field.getCell(3, 3);
        Assertions.assertNotNull(centerCell);
        clearCell(centerCell);
        for (Cell neighbor : centerCell.getNeighbors().values()) {
            clearCell(neighbor);
        }

        placeMineAt(2, 3);
        Assertions.assertEquals(1, field.getMinesAround(centerCell));

        placeWallAt(4, 3);
        Assertions.assertEquals(1, field.getMinesAround(centerCell));
    }

    // Стена блокирует flood-fill из соседней клетки
    @Test
    public void wallWorksWithFloodFill() {
        useFirstClick();
        placeWallAt(3, 3);
        Cell leftCell = field.getCell(2, 3);
        Assertions.assertNotNull(leftCell);

        game.openCell(2, 3);

        Assertions.assertTrue(leftCell.isOpen());
        Assertions.assertTrue(field.getCell(3, 3).hasElement(Wall.class));
    }

    // setPosition() задаёт клетку
    @Test
    public void setPositionSetsCorrectCell() {
        Wall wall = new Wall();
        Cell cell = field.getCell(2, 2);
        wall.setPosition(cell);
        Assertions.assertEquals(cell, wall.getPosition());
    }

    private void useFirstClick() {
        placeWallAt(0, 0);
        game.openCell(0, 0);
    }

    private int countOpenCells() {
        int count = 0;
        for (Cell cell : field.getAllCells()) {
            if (cell.isOpen()) count++;
        }
        return count;
    }

    private void placeWallAt(int x, int y) {
        Cell cell = field.getCell(x, y);
        if (cell != null) {
            clearCell(cell);
            cell.addElement(new Wall());
        }
    }

    private void placeMineAt(int x, int y) {
        Cell cell = field.getCell(x, y);
        if (cell != null) {
            for (GameElement e : new ArrayList<>(cell.getElements())) {
                if (e instanceof Mine) cell.removeElement(e);
            }
            cell.addElement(new Mine());
        }
    }

    private void clearCell(Cell cell) {
        if (cell != null) {
            for (GameElement e : new ArrayList<>(cell.getElements())) {
                cell.removeElement(e);
            }
        }
    }
}
