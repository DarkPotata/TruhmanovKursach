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
        // Тест готовит окружение: создаёт игру и панель игрового поля с мок-слушателем
        SwingUtilities.invokeAndWait(() -> {
            game = new Game(9, 9, 5, 2);
            game.start();
            field = game.getGameField();

            // Создаём мок-слушатель для GameFieldView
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

    @Test
    public void gameFieldViewExtendsJPanel() {
        // Тест проверяет, что GameFieldView является наследником JPanel
        Assertions.assertTrue(fieldView instanceof JPanel);
    }

    @Test
    public void gameFieldViewHasCorrectLayout() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что панель поля использует GridLayout с правильным количеством строк и столбцов (9x9)
        SwingUtilities.invokeAndWait(() -> {
            LayoutManager layout = fieldView.getLayout();
            Assertions.assertTrue(layout instanceof GridLayout);

            GridLayout gridLayout = (GridLayout) layout;
            Assertions.assertEquals(9, gridLayout.getRows());
            Assertions.assertEquals(9, gridLayout.getColumns());
        });
    }

    @Test
    public void gameFieldViewHasCorrectNumberOfWidgets() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что на панели поля ровно 81 дочерний компонент (9x9 ячеек)
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertEquals(81, fieldView.getComponentCount());

            // Все компоненты должны быть CellWidget
            for (Component comp : fieldView.getComponents()) {
                Assertions.assertTrue(comp instanceof CellWidget);
            }
        });
    }

    @Test
    public void gameFieldViewHasCorrectBackground() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что фон панели поля имеет правильный тёмный цвет (RGB: 40, 40, 50)
        SwingUtilities.invokeAndWait(() -> {
            Color bg = fieldView.getBackground();
            Assertions.assertEquals(new Color(40, 40, 50), bg);
        });
    }

    @Test
    public void gameFieldViewHasEmptyBorder() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что у панели поля есть отступ (EmptyBorder) для красивого отображения
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertNotNull(fieldView.getBorder());
            Assertions.assertTrue(fieldView.getBorder() instanceof javax.swing.border.EmptyBorder);
        });
    }

    @Test
    public void refreshDoesNotThrowException() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что метод refresh() не выбрасывает исключений
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertDoesNotThrow(() -> fieldView.refresh());
        });
    }

    @Test
    public void onCellClickedNotifiesListener() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что при клике на виджет, слушатель GameFieldClickListener получает координаты
        SwingUtilities.invokeAndWait(() -> {
            Cell cell = field.getCell(3, 3);
            CellWidget widget = findWidgetForCell(cell);

            Assertions.assertNotNull(widget);

            // Имитируем клик
            fieldView.onCellClicked(widget);

            Assertions.assertTrue(clickReceived, "Слушатель должен получить уведомление");
            Assertions.assertEquals(3, clickedX);
            Assertions.assertEquals(3, clickedY);
        });
    }

    @Test
    public void getWidgetReturnsCorrectWidget() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что метод getWidget() возвращает правильный виджет для ячейки
        SwingUtilities.invokeAndWait(() -> {
            Cell cell = field.getCell(5, 5);
            CellWidget widget = fieldView.getWidget(cell);

            Assertions.assertNotNull(widget);
            Assertions.assertEquals(cell, widget.getCell());
        });
    }

    @Test
    public void getFieldReturnsCorrectField() {
        // Тест проверяет, что метод getField() возвращает то же поле, что было передано в конструктор
        Assertions.assertEquals(field, fieldView.getField());
    }

    @Test
    public void isGameActiveDelegatesToListener() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что isGameActive() делегирует вызов слушателю
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertTrue(fieldView.isGameActive());
        });
    }

    @Test
    public void getMinesAroundDelegatesToListener() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что getMinesAround() делегирует вызов слушателю
        SwingUtilities.invokeAndWait(() -> {
            Cell cell = field.getCell(4, 4);
            int mines = fieldView.getMinesAround(cell);

            // Значение должно быть между 0 и 8
            Assertions.assertTrue(mines >= 0 && mines <= 8);
        });
    }

    @Test
    public void refreshUpdatesAllWidgets() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что после открытия ячейки и вызова refresh() все виджеты остаются на месте
        SwingUtilities.invokeAndWait(() -> {
            Cell cell = field.getCell(4, 4);
            cell.open(game);

            Assertions.assertDoesNotThrow(() -> fieldView.refresh());

            // Проверяем, что все виджеты всё ещё существуют
            for (Component comp : fieldView.getComponents()) {
                Assertions.assertTrue(comp instanceof CellWidget);
            }
        });
    }

    @Test
    public void gameFieldViewImplementsCellClickListener() {
        // Тест проверяет, что GameFieldView реализует интерфейс CellClickListener
        Assertions.assertTrue(fieldView instanceof CellWidget.CellClickListener);
    }

    // Вспомогательный метод для поиска виджета по ячейке
    private CellWidget findWidgetForCell(Cell cell) {
        // Ищет CellWidget, соответствующий указанной ячейке, среди всех дочерних компонентов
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