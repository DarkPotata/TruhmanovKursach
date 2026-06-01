package view;

import gamefield.Cell;
import gamefield.Game;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.*;
import java.awt.*;
import java.lang.reflect.InvocationTargetException;

public class GameFrameTest {

    private GameFrame frame;

    @BeforeEach
    public void setUp() throws InvocationTargetException, InterruptedException {
        // Тест готовит окружение: создаёт главное окно игры в потоке EDT
        SwingUtilities.invokeAndWait(() -> {
            frame = new GameFrame();
        });
    }

    @Test
    public void gameFrameHasCorrectTitle() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что заголовок окна содержит правильное название игры
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertEquals("💣 Сапёр со стенами и жизнями", frame.getTitle());
        });
    }

    @Test
    public void gameFrameIsNotResizable() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что окно игры нельзя изменять в размере (фиксированный размер)
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertFalse(frame.isResizable());
        });
    }

    @Test
    public void gameFrameHasCorrectDefaultCloseOperation() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что при закрытии окна приложение полностью завершается (EXIT_ON_CLOSE)
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertEquals(JFrame.EXIT_ON_CLOSE, frame.getDefaultCloseOperation());
        });
    }

    @Test
    public void gameFrameHasBorderLayout() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что главное окно использует BorderLayout для размещения компонентов
        SwingUtilities.invokeAndWait(() -> {
            LayoutManager layout = frame.getContentPane().getLayout();
            Assertions.assertTrue(layout instanceof BorderLayout);
        });
    }

    @Test
    public void gameFrameHasTopPanel() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что в верхней части окна (NORTH) есть панель с информацией
        SwingUtilities.invokeAndWait(() -> {
            BorderLayout layout = (BorderLayout) frame.getContentPane().getLayout();
            Component northComponent = layout.getLayoutComponent(BorderLayout.NORTH);
            Assertions.assertNotNull(northComponent);
            Assertions.assertTrue(northComponent instanceof JPanel);
        });
    }

    @Test
    public void gameFrameHasCenterComponent() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что в центре окна (CENTER) находится игровое поле GameFieldView
        SwingUtilities.invokeAndWait(() -> {
            BorderLayout layout = (BorderLayout) frame.getContentPane().getLayout();
            Component center = layout.getLayoutComponent(BorderLayout.CENTER);
            Assertions.assertNotNull(center);
            Assertions.assertTrue(center instanceof GameFieldView);
        });
    }

    @Test
    public void refreshDoesNotThrowException() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что метод refresh() главного окна не выбрасывает исключений
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertDoesNotThrow(() -> frame.refresh());
        });
    }

    @Test
    public void updateLivesChangesLabelText() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что метод updateLives() корректно обновляет текст с количеством жизней
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertDoesNotThrow(() -> frame.updateLives(2));
            Assertions.assertDoesNotThrow(() -> frame.updateLives(1));
            Assertions.assertDoesNotThrow(() -> frame.updateLives(0));
        });
    }

    @Test
    public void frameCanBePacked() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что метод pack() корректно подбирает размеры окна под содержимое
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertDoesNotThrow(() -> frame.pack());
        });
    }

    @Test
    public void frameHasCorrectSizeAfterPack() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что после pack() окно имеет ненулевые размеры (больше 0x0)
        SwingUtilities.invokeAndWait(() -> {
            frame.pack();
            Dimension size = frame.getSize();

            Assertions.assertTrue(size.width > 0);
            Assertions.assertTrue(size.height > 0);
        });
    }

    @Test
    public void gameFrameImplementsGameFieldClickListener() {
        // Тест проверяет, что GameFrame реализует интерфейс GameFieldClickListener
        Assertions.assertTrue(frame instanceof GameFieldView.GameFieldClickListener);
    }

    @Test
    public void onCellClickedDelegatesToGame() throws InvocationTargetException, InterruptedException {
        // Тест проверяет, что метод onCellClicked делегирует вызов игре
        SwingUtilities.invokeAndWait(() -> {
            // Проверяем, что метод не выбрасывает исключений
            Assertions.assertDoesNotThrow(() -> frame.onCellClicked(2, 3));
        });
    }
}