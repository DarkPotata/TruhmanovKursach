package view;

import gamefield.Cell;
import gamefield.Game;
import gamefield.GameField;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.lang.reflect.InvocationTargetException;

public class GameFieldViewTest {

    private Game game;
    private GameField field;
    private GameFieldView fieldView;
    private boolean clickReceived;
    private int clickedX, clickedY;

    @BeforeEach
    public void setUp() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            game = new Game(9, 9, 5, 2);
            game.start();
            field = game.getGameField();

            GameFieldView.GameFieldClickListener mockListener = new GameFieldView.GameFieldClickListener() {
                @Override
                public void onCellClicked(int x, int y) {
                    clickReceived = true;
                    clickedX = x;
                    clickedY = y;
                }

                @Override
                public boolean isGameActive() {
                    return true;
                }

                @Override
                public int getMinesAround(Cell cell) {
                    return field.getMinesAround(cell);
                }
            };

            fieldView = new GameFieldView(field, mockListener);
            clickReceived = false;
        });
    }

    // GameFieldView — наследник JPanel
    @Test
    public void gameFieldViewExtendsJPanel() {
        Assertions.assertTrue(fieldView instanceof JPanel);
    }

    // GridLayout 9x9 для поля 9x9
    @Test
    public void gameFieldViewHasCorrectLayout() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            LayoutManager layout = fieldView.getLayout();
            Assertions.assertTrue(layout instanceof GridLayout);

            GridLayout gridLayout = (GridLayout) layout;
            Assertions.assertEquals(9, gridLayout.getRows());
            Assertions.assertEquals(9, gridLayout.getColumns());
        });
    }

    // На панели 81 виджет (9x9)
    @Test
    public void gameFieldViewHasCorrectNumberOfWidgets() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertEquals(81, fieldView.getComponentCount());

            for (Component comp : fieldView.getComponents()) {
                Assertions.assertTrue(comp instanceof CellWidget);
            }
        });
    }

    // Фон панели — тёмно-серый (40, 40, 50)
    @Test
    public void gameFieldViewHasCorrectBackground() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            Color bg = fieldView.getBackground();
            Assertions.assertEquals(new Color(40, 40, 50), bg);
        });
    }

    // У панели есть EmptyBorder
    @Test
    public void gameFieldViewHasEmptyBorder() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertNotNull(fieldView.getBorder());
            Assertions.assertTrue(fieldView.getBorder() instanceof javax.swing.border.EmptyBorder);
        });
    }

    // refresh() не бросает исключение
    @Test
    public void refreshDoesNotThrowException() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertDoesNotThrow(() -> fieldView.refresh());
        });
    }

    // onCellClicked() передаёт координаты слушателю
    @Test
    public void onCellClickedNotifiesListener() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            Cell cell = field.getCell(3, 3);
            CellWidget widget = findWidgetForCell(cell);

            Assertions.assertNotNull(widget);

            fieldView.onCellClicked(widget);

            Assertions.assertTrue(clickReceived, "Слушатель должен получить уведомление");
            Assertions.assertEquals(3, clickedX);
            Assertions.assertEquals(3, clickedY);
        });
    }

    // getWidget() возвращает виджет для клетки
    @Test
    public void getWidgetReturnsCorrectWidget() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            Cell cell = field.getCell(5, 5);
            CellWidget widget = fieldView.getWidget(cell);

            Assertions.assertNotNull(widget);
            Assertions.assertEquals(cell, widget.getCell());
        });
    }

    // getField() возвращает то же поле, что передано в конструктор
    @Test
    public void getFieldReturnsCorrectField() {
        Assertions.assertEquals(field, fieldView.getField());
    }

    // isGameActive() делегирует слушателю
    @Test
    public void isGameActiveDelegatesToListener() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertTrue(fieldView.isGameActive());
        });
    }

    // getMinesAround() делегирует слушателю
    @Test
    public void getMinesAroundDelegatesToListener() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            Cell cell = field.getCell(4, 4);
            int mines = fieldView.getMinesAround(cell);

            Assertions.assertTrue(mines >= 0 && mines <= 8);
        });
    }

    // refresh() после открытия клетки не ломает виджеты
    @Test
    public void refreshUpdatesAllWidgets() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            Cell cell = field.getCell(4, 4);
            cell.open(game);

            Assertions.assertDoesNotThrow(() -> fieldView.refresh());

            for (Component comp : fieldView.getComponents()) {
                Assertions.assertTrue(comp instanceof CellWidget);
            }
        });
    }

    // GameFieldView реализует CellClickListener
    @Test
    public void gameFieldViewImplementsCellClickListener() {
        Assertions.assertTrue(fieldView instanceof CellWidget.CellClickListener);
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
}
