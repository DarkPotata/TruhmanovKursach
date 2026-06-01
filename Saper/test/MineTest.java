import gameelement.Mine;
import gamefield.Cell;
import gamefield.Game;
import gamefield.GameField;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MineTest {

    private Game game;
    private GameField field;

    @BeforeEach
    public void setUp() {
        game = new Game(9, 9, 5, 2);
        game.start();
        field = game.getGameField();
    }

    @Test
    public void onOpenDecreasesLives() {
        Cell c = field.getCell(1, 1);
        Assertions.assertNotNull(c);

        Mine m = new Mine();
        c.addElement(m);

        int livesBefore = game.getLives();
        m.onOpen(game);

        Assertions.assertEquals(livesBefore - 1, game.getLives());
    }

    @Test
    public void onOpenWithZeroLivesEndsGame() {
        Cell c = field.getCell(2, 2);
        Assertions.assertNotNull(c);

        Mine m = new Mine();
        c.addElement(m);

        // Уменьшаем жизни до 1
        game.reduceLives();
        game.reduceLives();
        Assertions.assertEquals(1, game.getLives());

        // Последняя мина
        m.onOpen(game);

        Assertions.assertEquals(0, game.getLives());
        Assertions.assertFalse(game.isGameActive());
    }

    @Test
    public void setPositionAndGetPositionWork() {
        Mine m = new Mine();
        Cell c = field.getCell(3, 3);
        Assertions.assertNotNull(c);

        Assertions.assertNull(m.getPosition());

        m.setPosition(c);
        Assertions.assertEquals(c, m.getPosition());
    }
}