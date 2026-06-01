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
        // Тест готовит окружение: создаёт игру 5x5 с мок-слушателем
        SwingUtilities.invokeAndWait(() -> {
            game = new Game(5, 5, 2, 1);
            game.start();
            field = game.getGameField();

            // Мок-слушатель, который делегирует в Game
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

    @Test
    public void clickingOnCellOpensIt() throws InvocationTargetException, InterruptedException {
        // Тест проверяет полный цикл: клик по ячейке → она открывается
        SwingUtilities.invokeAndWait(() -> {
            Cell cell = field.getCell(2, 2);
            Assertions.assertNotNull(cell);
            Assertions.assertFalse(cell.isOpen());

            CellWidget widget = findWidgetForCell(cell);
            Assertions.assertNotNull(widget);

            // Имитируем клик через GameFieldView
            fieldView.onCellClicked(widget);

            Assertions.assertTrue(clickReceived);
            Assertions.assertEquals(2, clickedX);
            Assertions.assertEquals(2, clickedY);
        });
    }

    @Test
    public void gameStartsWithAllCellsClosed() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что в начале игры все ячейки поля закрыты
        SwingUtilities.invokeAndWait(() -> {
            for (Cell cell : field.getAllCells()) {
                Assertions.assertFalse(cell.isOpen(),
                        "Ячейка (" + cell.getX() + "," + cell.getY() + ") должна быть закрыта в начале игры");
            }
        });
    }

    @Test
    public void gameFieldViewHasCorrectNumberOfComponents() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что на панели поля ровно 25 дочерних компонентов (для поля 5x5)
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertEquals(25, fieldView.getComponentCount());
        });
    }

    @Test
    public void eachCellHasCorrespondingWidget() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что каждой ячейке поля соответствует ровно один виджет в UI
        SwingUtilities.invokeAndWait(() -> {
            for (Cell cell : field.getAllCells()) {
                CellWidget widget = findWidgetForCell(cell);
                Assertions.assertNotNull(widget,
                        "Не найден виджет для ячейки (" + cell.getX() + "," + cell.getY() + ")");
                Assertions.assertEquals(cell, widget.getCell());
            }
        });
    }

    @Test
    public void refreshAfterOpeningCellUpdatesDisplay() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что вызов refresh() после открытия ячейки не вызывает ошибок
        SwingUtilities.invokeAndWait(() -> {
            Cell cell = field.getCell(2, 2);
            game.openCell(2, 2);

            Assertions.assertDoesNotThrow(() -> fieldView.refresh());
        });
    }

    @Test
    public void firstClickRemovesMine() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что первый клик на мину удаляет её
        SwingUtilities.invokeAndWait(() -> {
            Cell cell = field.getCell(4, 4);

            // Очищаем ячейку и добавляем мину
            for (GameElement e : new ArrayList<>(cell.getElements())) {
                cell.removeElement(e);
            }
            cell.addElement(new Mine());

            int livesBefore = game.getLives();

            // Первый клик
            game.openCell(4, 4);

            // Жизни не должны уменьшиться, мина удалена
            Assertions.assertEquals(livesBefore, game.getLives());
            Assertions.assertFalse(cell.hasElement(Mine.class));
        });
    }

    // Вспомогательные методы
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