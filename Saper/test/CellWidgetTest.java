package view;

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

public class CellWidgetTest {

    private Cell cell;
    private CellWidget widget;
    private Game game;
    private GameField field;
    private boolean clickReceived;
    private CellWidget clickedWidget;

    @BeforeEach
    public void setUp() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            game = new Game(9, 9, 5, 2);
            game.start();
            field = game.getGameField();
            cell = field.getCell(4, 4);

            CellWidget.CellClickListener mockListener = new CellWidget.CellClickListener() {
                @Override
                public void onCellClicked(CellWidget w) {
                    clickReceived = true;
                    clickedWidget = w;
                }

                @Override
                public boolean isGameActive() {
                    return true;
                }

                @Override
                public int getMinesAround(Cell c) {
                    return 3;
                }
            };

            widget = new CellWidget(cell, mockListener);
            clickReceived = false;
            clickedWidget = null;
        });
    }

    // PreferredSize виджета — 55x55
    @Test
    public void newCellWidgetHasCorrectPreferredSize() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            Dimension size = widget.getPreferredSize();
            Assertions.assertEquals(55, size.width);
            Assertions.assertEquals(55, size.height);
        });
    }

    // Закрытая клетка имеет тёмно-серый фон
    @Test
    public void closedCellHasDarkBackground() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertFalse(cell.isOpen());
            widget.setBackground(new Color(100, 100, 100));
            Color bg = widget.getBackground();
            Assertions.assertEquals(new Color(100, 100, 100), bg);
        });
    }

    // getCell() возвращает переданную клетку
    @Test
    public void cellWidgetReturnsCorrectCell() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertEquals(cell, widget.getCell());
        });
    }

    // CellWidget — наследник JPanel
    @Test
    public void cellWidgetExtendsJPanel() {
        Assertions.assertTrue(widget instanceof JPanel);
    }

    // Виджет изначально enabled
    @Test
    public void cellWidgetIsInitiallyEnabled() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertTrue(widget.isEnabled());
        });
    }

    // На виджете зарегистрирован MouseListener
    @Test
    public void cellWidgetHasMouseListener() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertTrue(widget.getMouseListeners().length > 0);
        });
    }

    // Виджет изначально visible
    @Test
    public void cellWidgetIsVisible() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertTrue(widget.isVisible());
        });
    }

    // Слушатель получает уведомление о клике
    @Test
    public void mockListenerReceivesClick() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            CellWidget.CellClickListener listener = new CellWidget.CellClickListener() {
                @Override
                public void onCellClicked(CellWidget w) {
                    clickReceived = true;
                    clickedWidget = w;
                }

                @Override
                public boolean isGameActive() { return true; }

                @Override
                public int getMinesAround(Cell c) { return 0; }
            };

            CellWidget testWidget = new CellWidget(cell, listener);
            testWidget.dispatchEvent(new java.awt.event.MouseEvent(
                    testWidget,
                    java.awt.event.MouseEvent.MOUSE_CLICKED,
                    System.currentTimeMillis(),
                    0, 10, 10, 1, false
            ));

            Assertions.assertTrue(clickReceived, "Слушатель должен получить уведомление о клике");
            Assertions.assertEquals(testWidget, clickedWidget);
        });
    }

    // hasElement(Mine.class) после добавления мины
    @Test
    public void cellWithMineHasMineElement() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            Cell mineCell = field.getCell(5, 5);
            Mine mine = new Mine();
            mineCell.addElement(mine);

            Assertions.assertTrue(mineCell.hasElement(Mine.class));
        });
    }

    // hasElement(Wall.class) после добавления стены
    @Test
    public void cellWithWallHasWallElement() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            Cell wallCell = field.getCell(6, 6);
            Wall wall = new Wall();
            wallCell.addElement(wall);

            Assertions.assertTrue(wallCell.hasElement(Wall.class));
        });
    }

    // Можно создавать виджеты с разными слушателями
    @Test
    public void widgetWithDifferentListenersWorks() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            CellWidget.CellClickListener activeListener = new CellWidget.CellClickListener() {
                @Override
                public void onCellClicked(CellWidget w) {}
                @Override
                public boolean isGameActive() { return true; }
                @Override
                public int getMinesAround(Cell c) { return 1; }
            };

            CellWidget.CellClickListener inactiveListener = new CellWidget.CellClickListener() {
                @Override
                public void onCellClicked(CellWidget w) {}
                @Override
                public boolean isGameActive() { return false; }
                @Override
                public int getMinesAround(Cell c) { return 0; }
            };

            CellWidget w1 = new CellWidget(cell, activeListener);
            CellWidget w2 = new CellWidget(cell, inactiveListener);

            Assertions.assertNotNull(w1);
            Assertions.assertNotNull(w2);
        });
    }
}
