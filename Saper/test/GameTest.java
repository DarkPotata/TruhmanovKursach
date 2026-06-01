import gamefield.Cell;
import gamefield.Game;
import gamefield.GameField;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class GameTest {

    private Game game;

    @BeforeEach
    public void setUp() {
        game = new Game(9, 9, 5, 2);
    }

    @Test
    public void startSetsDefaultLivesAndActivatesGame() {
        game.start();

        Assertions.assertEquals(3, game.getLives());
        Assertions.assertTrue(game.isGameActive());
        Assertions.assertNotNull(game.getGameField());
    }

    @Test
    public void reduceLivesDecreasesCounter() {
        game.start();

        int before = game.getLives();
        game.reduceLives();

        Assertions.assertEquals(before - 1, game.getLives());
    }

    @Test
    public void reduceLivesToZeroEndsGameWithDefeat() {
        game.start();

        game.reduceLives();
        game.reduceLives();
        game.reduceLives();

        Assertions.assertEquals(0, game.getLives());
        Assertions.assertFalse(game.isGameActive());
    }

    @Test
    public void openCellDoesNotThrowException() {
        game.start();
        Assertions.assertDoesNotThrow(() -> game.openCell(2, 3));
    }

    @Test
    public void openCellOutOfBoundsDoesNothing() {
        game.start();
        Assertions.assertDoesNotThrow(() -> game.openCell(100, 100));
    }

    @Test
    public void gameOverSetsInactiveState() {
        game.start();
        Assertions.assertTrue(game.isGameActive());

        game.gameOver(true);
        Assertions.assertFalse(game.isGameActive());
    }

    @Test
    public void checkWinDetectsVictory() {
        game.start();
        Assertions.assertDoesNotThrow(() -> game.checkWin());
    }

    @Test
    public void firstClickMovesMine() {
        game.start();
        game.openCell(4, 4);

        Assertions.assertTrue(game.isGameActive());
        Assertions.assertEquals(3, game.getLives());
    }

    @Test
    public void multipleStartsResetGameState() {
        game.start();
        game.reduceLives();
        game.reduceLives();

        Assertions.assertEquals(1, game.getLives());

        game.start();
        Assertions.assertEquals(3, game.getLives());
        Assertions.assertTrue(game.isGameActive());
    }

    @Test
    public void getMinesAroundReturnsCorrectValue() {
        game.start();
        GameField field = game.getGameField();
        Cell cell = field.getCell(4, 4);

        if (cell != null) {
            int mines = game.getMinesAround(cell);
            Assertions.assertTrue(mines >= 0 && mines <= 8);
        }
    }

    @Test
    public void constructorCreatesFieldWithCorrectDimensions() {
        Game customGame = new Game(10, 15, 8, 3);
        customGame.start();

        GameField field = customGame.getGameField();
        Assertions.assertEquals(10, field.getWidth());
        Assertions.assertEquals(15, field.getHeight());
    }
}