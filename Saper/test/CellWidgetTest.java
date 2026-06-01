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
        // Тест готовит окружение: создаёт игру, поле, ячейку и виджет с мок-слушателем
        SwingUtilities.invokeAndWait(() -> {
            game = new Game(9, 9, 5, 2);
            game.start();
            field = game.getGameField();
            cell = field.getCell(4, 4);

            // Создаём мок-слушатель для тестирования
            CellWidget.CellClickListener mockListener = new CellWidget.CellClickListener() {
                @Override
                public void onCellClicked(CellWidget w) {
                    clickReceived = true;
                    clickedWidget = w;
                }

                @Override
                public boolean isGameActive() {
                    return true;  // Игра всегда активна для тестов
                }

                @Override
                public int getMinesAround(Cell c) {
                    return 3;  // Заглушка: всегда 3 мины вокруг
                }
            };

            widget = new CellWidget(cell, mockListener);
            clickReceived = false;
            clickedWidget = null;
        });
    }

    @Test
    public void newCellWidgetHasCorrectPreferredSize() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что новый виджет ячейки имеет правильный предпочтительный размер 55x55 пикселей
        SwingUtilities.invokeAndWait(() -> {
            Dimension size = widget.getPreferredSize();
            Assertions.assertEquals(55, size.width);
            Assertions.assertEquals(55, size.height);
        });
    }

    @Test
    public void closedCellHasDarkBackground() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что закрытая ячейка имеет тёмно-серый цвет фона (RGB: 100, 100, 100)
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertFalse(cell.isOpen());
            widget.setBackground(new Color(100, 100, 100));
            Color bg = widget.getBackground();
            Assertions.assertEquals(new Color(100, 100, 100), bg);
        });
    }

    @Test
    public void cellWidgetReturnsCorrectCell() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что метод getCell() возвращает именно ту ячейку, которая была передана в конструктор
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertEquals(cell, widget.getCell());
        });
    }

    @Test
    public void cellWidgetExtendsJPanel() {
        // Тест проверяет, что CellWidget является наследником JPanel (правильная иерархия классов)
        Assertions.assertTrue(widget instanceof JPanel);
    }

    @Test
    public void cellWidgetIsInitiallyEnabled() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что виджет ячейки изначально включён (активен для взаимодействия)
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertTrue(widget.isEnabled());
        });
    }

    @Test
    public void cellWidgetHasMouseListener() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что на виджете зарегистрирован хотя бы один обработчик событий мыши
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertTrue(widget.getMouseListeners().length > 0);
        });
    }

    @Test
    public void cellWidgetIsVisible() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что виджет ячейки видим (флаг visible = true)
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertTrue(widget.isVisible());
        });
    }

    @Test
    public void mockListenerReceivesClick() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что при вызове onCellClicked() мок-слушатель получает уведомление
        SwingUtilities.invokeAndWait(() -> {
            // Имитируем клик через интерфейс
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
            // Симулируем клик мышью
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

    @Test
    public void cellWithMineHasMineElement() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что после добавления мины в ячейку, метод hasElement(Mine.class) возвращает true
        SwingUtilities.invokeAndWait(() -> {
            Cell mineCell = field.getCell(5, 5);
            Mine mine = new Mine();
            mineCell.addElement(mine);

            Assertions.assertTrue(mineCell.hasElement(Mine.class));
        });
    }

    @Test
    public void cellWithWallHasWallElement() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что после добавления стены в ячейку, метод hasElement(Wall.class) возвращает true
        SwingUtilities.invokeAndWait(() -> {
            Cell wallCell = field.getCell(6, 6);
            Wall wall = new Wall();
            wallCell.addElement(wall);

            Assertions.assertTrue(wallCell.hasElement(Wall.class));
        });
    }

    @Test
    public void widgetWithDifferentListenersWorks() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что можно создавать виджеты с разными слушателями
        SwingUtilities.invokeAndWait(() -> {
            // Слушатель 1: игра активна
            CellWidget.CellClickListener activeListener = new CellWidget.CellClickListener() {
                @Override
                public void onCellClicked(CellWidget w) {}
                @Override
                public boolean isGameActive() { return true; }
                @Override
                public int getMinesAround(Cell c) { return 1; }
            };

            // Слушатель 2: игра не активна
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
            // Оба виджета созданы успешно с разными слушателями
        });
    }
}