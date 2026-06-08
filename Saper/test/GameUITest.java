package view;

import gameelement.GameElement;
import gameelement.Mine;
import gameelement.Wall;
import gamefield.Cell;
import gamefield.Game;
import gamefield.GameField;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;

public class GameUITest {

    private Game game;
    private GameField field;
    private GameFieldView fieldView;
    private boolean clickReceived;
    private int clickedX, clickedY;

    @BeforeEach
    public void setUp() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            game = new Game(5, 5, 2, 1);
            game.start();
            field = game.getGameField();

            GameFieldView.GameFieldClickListener listener = new GameFieldView.GameFieldClickListener() {
                @Override
                public void onCellClicked(int x, int y) {
                    clickReceived = true;
                    clickedX = x;
                    clickedY = y;
                    game.openCell(x, y);
                }

                @Override
                public boolean isGameActive() {
                    return game.isGameActive();
                }

                @Override
                public int getMinesAround(Cell cell) {
                    return game.getMinesAround(cell);
                }
            };

            fieldView = new GameFieldView(field, listener);
            clickReceived = false;
        });
    }

    // Клик по ячейке передаёт координаты слушателю
    @Test
    public void clickingOnCellOpensIt() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            Cell cell = field.getCell(2, 2);
            Assertions.assertNotNull(cell);
            Assertions.assertFalse(cell.isOpen());

            CellWidget widget = findWidgetForCell(cell);
            Assertions.assertNotNull(widget);

            fieldView.onCellClicked(widget);

            Assertions.assertTrue(clickReceived);
            Assertions.assertEquals(2, clickedX);
            Assertions.assertEquals(2, clickedY);
        });
    }

    // В начале игры все клетки закрыты
    @Test
    public void gameStartsWithAllCellsClosed() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            for (Cell cell : field.getAllCells()) {
                Assertions.assertFalse(cell.isOpen(),
                        "Ячейка (" + cell.getX() + "," + cell.getY() + ") должна быть закрыта в начале игры");
            }
        });
    }

    // На панели 5x5 ровно 25 виджетов
    @Test
    public void gameFieldViewHasCorrectNumberOfComponents() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertEquals(25, fieldView.getComponentCount());
        });
    }

    // Каждой клетке соответствует один CellWidget
    @Test
    public void eachCellHasCorrespondingWidget() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            for (Cell cell : field.getAllCells()) {
                CellWidget widget = findWidgetForCell(cell);
                Assertions.assertNotNull(widget,
                        "Не найден виджет для ячейки (" + cell.getX() + "," + cell.getY() + ")");
                Assertions.assertEquals(cell, widget.getCell());
            }
        });
    }

    // refresh() после открытия клетки не бросает исключение
    @Test
    public void refreshAfterOpeningCellUpdatesDisplay() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            Cell cell = field.getCell(2, 2);
            game.openCell(2, 2);

            Assertions.assertDoesNotThrow(() -> fieldView.refresh());
        });
    }

    // Первый клик на мину переносит её, жизни не теряются
    @Test
    public void firstClickRemovesMine() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            Cell cell = field.getCell(4, 4);

            for (GameElement e : new ArrayList<>(cell.getElements())) {
                cell.removeElement(e);
            }
            cell.addElement(new Mine());

            int livesBefore = game.getLives();

            game.openCell(4, 4);

            Assertions.assertEquals(livesBefore, game.getLives());
            Assertions.assertFalse(cell.hasElement(Mine.class));
        });
    }

    private CellWidget findWidgetForCell(Cell cell) {
        for (Component comp : fieldView.getComponents()) {
            if (comp instanceof CellWidget) {
                CellWidget widget = (CellWidget) comp;
                if (widget.getCell() == cell) {
                    return widget;
                }
            }
        }
        return null;
    }

    private void placeWallAt(int x, int y) {
        Cell cell = field.getCell(x, y);
        if (cell != null) {
            for (GameElement e : new ArrayList<>(cell.getElements())) {
                if (e instanceof Wall) cell.removeElement(e);
            }
            Wall wall = new Wall();
            cell.addElement(wall);
        }
    }
}
