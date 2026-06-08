import gameelement.GameElement;
import gameelement.Mine;
import gameelement.Wall;
import gamefield.Cell;
import gamefield.Game;
import gamefield.GameField;
import java.util.ArrayList;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class GameTest {

    private Game game;
    private GameField field;

    @BeforeEach
    public void setUp() {
        game = new Game(9, 9, 5, 2);
    }

    // start() выставляет 3 жизни, активирует игру и закрывает все клетки
    @Test
    public void startSetsDefaultLivesAndActivatesGame() {
        game.start();
        field = game.getGameField();

        assertModelState(3, true, false);
        Assertions.assertNotNull(field);
        assertAllCellsClosed();
    }

    // openCell() открывает клетку и сохраняет активность игры
    @Test
    public void openCellOpensCellAndKeepsGameActive() {
        game.start();
        field = game.getGameField();

        game.openCell(2, 3);

        assertModelState(3, true, false);
        assertCellOpen(2, 3, true);
    }

    // openCell() за границами поля ничего не делает
    @Test
    public void openCellOutOfBoundsLeavesStateUnchanged() {
        game.start();
        field = game.getGameField();
        int openBefore = countOpenCells();

        game.openCell(100, 100);

        assertModelState(3, true, false);
        Assertions.assertEquals(openBefore, countOpenCells());
    }

    // Повторный openCell() по открытой клетке идемпотентен
    @Test
    public void openCellOnAlreadyOpenCellIsIdempotent() {
        game.start();
        field = game.getGameField();
        game.openCell(2, 2);
        int openAfterFirst = countOpenCells();

        game.openCell(2, 2);

        assertModelState(3, true, false);
        Assertions.assertEquals(openAfterFirst, countOpenCells());
    }

    // openCell() при неактивной игре не меняет состояние
    @Test
    public void openCellWhenGameInactiveLeavesStateUnchanged() {
        game = new Game(5, 5, 0, 0);
        game.start();
        field = game.getGameField();
        useFirstClick();
        loseAllLives();
        int openBefore = countOpenCells();

        game.openCell(4, 4);

        Assertions.assertEquals(openBefore, countOpenCells());
        assertModelState(0, false, false);
    }

    // Первый клик безопасен: мина переносится, жизни не теряются
    @Test
    public void firstClickMovesMine() {
        Game testGame = new Game(9, 9, 20, 4);
        testGame.start();
        GameField testField = testGame.getGameField();
        Cell cell = testField.getCell(4, 4);
        Assertions.assertNotNull(cell);

        clearCell(cell);
        cell.addElement(new Mine());

        testGame.openCell(4, 4);

        Assertions.assertFalse(cell.hasElement(Mine.class), "Мина должна быть перенесена с первой клетки");
        Assertions.assertTrue(cell.isOpen());
        Assertions.assertEquals(3, testGame.getLives());
        Assertions.assertTrue(testGame.isGameActive());
    }

    // Повторный start() сбрасывает жизни и закрывает все клетки
    @Test
    public void multipleStartsResetGameState() {
        game.start();
        field = game.getGameField();
        useFirstClickOn(game, field);
        placeMineAt(4, 4);
        game.openCell(4, 4);
        Assertions.assertEquals(2, game.getLives());

        game.start();
        field = game.getGameField();

        assertModelState(3, true, false);
        assertAllCellsClosed();
    }

    // Состояние модели проверяется после каждой команды игрока
    @Test
    public void scenarioStateCheckedAfterEachPlayerCommand() {
        game = new Game(5, 5, 0, 0);
        game.start();
        field = game.getGameField();

        assertModelState(3, true, false);
        assertAllCellsClosed();

        useFirstClick();
        assertModelState(3, true, false);
        Assertions.assertTrue(field.getCell(0, 0).isOpen());

        placeMineAt(4, 4);
        game.openCell(4, 4);
        assertModelState(2, true, false);
        assertCellOpen(4, 4, true);

        game.openCell(4, 4);
        assertModelState(2, true, false);
    }

    // getMinesAround() возвращает значение от 0 до 8
    @Test
    public void getMinesAroundReturnsCorrectValue() {
        game.start();
        field = game.getGameField();
        Cell cell = field.getCell(4, 4);
        Assertions.assertNotNull(cell);

        int mines = game.getMinesAround(cell);
        Assertions.assertTrue(mines >= 0 && mines <= 8);
    }

    // Конструктор создаёт поле с заданными размерами
    @Test
    public void constructorCreatesFieldWithCorrectDimensions() {
        Game customGame = new Game(10, 15, 8, 3);
        customGame.start();

        GameField customField = customGame.getGameField();
        Assertions.assertEquals(10, customField.getWidth());
        Assertions.assertEquals(15, customField.getHeight());
        Assertions.assertEquals(3, customGame.getLives());
        Assertions.assertTrue(customGame.isGameActive());
    }

    private void assertModelState(int lives, boolean active, boolean win) {
        Assertions.assertEquals(lives, game.getLives());
        Assertions.assertEquals(active, game.isGameActive());
        Assertions.assertEquals(win, game.isWin());
    }

    private void assertCellOpen(int x, int y, boolean open) {
        Cell cell = field.getCell(x, y);
        Assertions.assertNotNull(cell);
        Assertions.assertEquals(open, cell.isOpen());
    }

    private void assertAllCellsClosed() {
        for (Cell cell : field.getAllCells()) {
            Assertions.assertFalse(cell.isOpen());
        }
    }

    private int countOpenCells() {
        int count = 0;
        for (Cell cell : field.getAllCells()) {
            if (cell.isOpen()) count++;
        }
        return count;
    }

    private void useFirstClick() {
        useFirstClickOn(game, field);
    }

    private static void useFirstClickOn(Game g, GameField f) {
        Cell cell = f.getCell(0, 0);
        Assertions.assertNotNull(cell);
        for (GameElement e : new ArrayList<>(cell.getElements())) {
            cell.removeElement(e);
        }
        cell.addElement(new Wall());
        g.openCell(0, 0);
    }

    private void loseAllLives() {
        placeMineAt(1, 1);
        game.openCell(1, 1);
        placeMineAt(2, 2);
        game.openCell(2, 2);
        placeMineAt(3, 3);
        game.openCell(3, 3);
    }

    private void clearCell(Cell cell) {
        for (GameElement e : new ArrayList<>(cell.getElements())) {
            cell.removeElement(e);
        }
    }

    private void placeMineAt(int x, int y) {
        Cell cell = field.getCell(x, y);
        Assertions.assertNotNull(cell);
        clearCell(cell);
        cell.addElement(new Mine());
    }
}
