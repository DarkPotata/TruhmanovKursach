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
import java.util.List;

/**
 * Порядок переходов состояния модели после каждой команды игрока.
 * Журнал шагов ведётся в тесте (снимки состояния), модель не меняется.
 */
public class EventOrderTest {

    private Game game;
    private GameField field;
    private final List<StateSnapshot> trace = new ArrayList<>();

    @BeforeEach
    public void setUp() {
        game = new Game(5, 5, 0, 0);
        game.start();
        field = game.getGameField();
        trace.clear();
        record("start");
    }

    // Сначала уменьшаются жизни, затем игра завершается
    @Test
    public void mineOpenReducesLivesBeforeGameEnds() {
        useFirstClick();
        placeMineAt(1, 1);
        act("open mine (1,1)", () -> game.openCell(1, 1));
        assertStep("after first mine", 2, true, false);

        placeMineAt(2, 2);
        act("open mine (2,2)", () -> game.openCell(2, 2));
        assertStep("after second mine", 1, true, false);

        placeMineAt(3, 3);
        act("open mine (3,3)", () -> game.openCell(3, 3));
        assertStep("after third mine", 0, false, false);

        StateSnapshot beforeDefeat = trace.get(trace.size() - 2);
        StateSnapshot defeat = trace.get(trace.size() - 1);
        Assertions.assertTrue(beforeDefeat.lives > 0 && beforeDefeat.active,
                "перед поражением жизни > 0 и игра активна");
        Assertions.assertEquals(0, defeat.lives, "сначала жизни становятся 0");
        Assertions.assertFalse(defeat.active, "затем игра завершается");
        Assertions.assertTrue(field.getCell(3, 3).isOpen());
    }

    // Открытие одной стены открывает все стены после открытия первой
    @Test
    public void wallOpenOpensAllWallsAfterFirstWallCellOpens() {
        useFirstClick();
        placeWallAt(1, 1);
        placeWallAt(2, 2);

        act("open wall (1,1)", () -> game.openCell(1, 1));

        Assertions.assertTrue(field.getCell(1, 1).isOpen(), "сначала открывается кликнутая стена");
        Assertions.assertTrue(field.getCell(2, 2).isOpen(), "затем открываются остальные стены");
        assertStep("after wall chain", 3, true, false);
    }

    // Попадание на мину при оставшихся жизнях не завершает игру
    @Test
    public void mineHitWhileLivesRemainDoesNotEndGame() {
        useFirstClick();
        placeMineAt(2, 2);

        act("open mine with lives left", () -> game.openCell(2, 2));

        StateSnapshot last = trace.get(trace.size() - 1);
        Assertions.assertEquals(2, last.lives);
        Assertions.assertTrue(last.active);
        Assertions.assertFalse(last.win);
        Assertions.assertTrue(field.getCell(2, 2).isOpen());
    }

    // Каждый шаг добавляет снимок состояния с согласованными полями
    @Test
    public void eachStepAppendsSnapshotWithConsistentState() {
        useFirstClick();
        int traceSizeAfterFirst = trace.size();

        placeMineAt(3, 3);
        act("open (3,3)", () -> game.openCell(3, 3));

        Assertions.assertEquals(traceSizeAfterFirst + 1, trace.size());
        for (StateSnapshot step : trace) {
            Assertions.assertTrue(step.lives >= 0 && step.lives <= 3);
            if (!step.active) {
                Assertions.assertTrue(step.lives == 0 || step.win,
                        "неактивная игра только при поражении или победе");
            }
        }
    }

    private void act(String label, Runnable action) {
        action.run();
        record(label);
    }

    private void record(String label) {
        trace.add(new StateSnapshot(label, game, field));
    }

    private void assertStep(String label, int lives, boolean active, boolean win) {
        StateSnapshot last = trace.get(trace.size() - 1);
        Assertions.assertEquals(lives, last.lives, label + ": жизни");
        Assertions.assertEquals(active, last.active, label + ": активность");
        Assertions.assertEquals(win, last.win, label + ": победа");
    }

    private void useFirstClick() {
        act("first click", () -> {
            placeWallAt(0, 0);
            game.openCell(0, 0);
        });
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

    private void placeWallAt(int x, int y) {
        Cell cell = field.getCell(x, y);
        Assertions.assertNotNull(cell);
        for (GameElement e : new ArrayList<>(cell.getElements())) {
            if (e instanceof Wall) cell.removeElement(e);
        }
        cell.addElement(new Wall());
    }

    private static final class StateSnapshot {
        final String action;
        final int lives;
        final boolean active;
        final boolean win;
        final int openCells;

        StateSnapshot(String action, Game game, GameField field) {
            this.action = action;
            this.lives = game.getLives();
            this.active = game.isGameActive();
            this.win = game.isWin();
            this.openCells = countOpen(field);
        }

        private static int countOpen(GameField field) {
            int n = 0;
            for (Cell c : field.getAllCells()) {
                if (c.isOpen()) n++;
            }
            return n;
        }
    }
}
