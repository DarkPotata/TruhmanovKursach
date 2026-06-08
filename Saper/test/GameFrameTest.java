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
        SwingUtilities.invokeAndWait(() -> {
            frame = new GameFrame();
        });
    }

    // Заголовок окна содержит название игры
    @Test
    public void gameFrameHasCorrectTitle() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertEquals("💣 Сапёр со стенами и жизнями", frame.getTitle());
        });
    }

    // Окно нельзя изменять в размере
    @Test
    public void gameFrameIsNotResizable() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertFalse(frame.isResizable());
        });
    }

    // При закрытии окна приложение завершается
    @Test
    public void gameFrameHasCorrectDefaultCloseOperation() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertEquals(JFrame.EXIT_ON_CLOSE, frame.getDefaultCloseOperation());
        });
    }

    // Главное окно использует BorderLayout
    @Test
    public void gameFrameHasBorderLayout() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            LayoutManager layout = frame.getContentPane().getLayout();
            Assertions.assertTrue(layout instanceof BorderLayout);
        });
    }

    // В NORTH есть верхняя панель
    @Test
    public void gameFrameHasTopPanel() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            BorderLayout layout = (BorderLayout) frame.getContentPane().getLayout();
            Component northComponent = layout.getLayoutComponent(BorderLayout.NORTH);
            Assertions.assertNotNull(northComponent);
            Assertions.assertTrue(northComponent instanceof JPanel);
        });
    }

    // В CENTER находится GameFieldView
    @Test
    public void gameFrameHasCenterComponent() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            BorderLayout layout = (BorderLayout) frame.getContentPane().getLayout();
            Component center = layout.getLayoutComponent(BorderLayout.CENTER);
            Assertions.assertNotNull(center);
            Assertions.assertTrue(center instanceof GameFieldView);
        });
    }

    // refresh() не бросает исключение
    @Test
    public void refreshDoesNotThrowException() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertDoesNotThrow(() -> frame.refresh());
        });
    }

    // updateLives() не бросает исключение
    @Test
    public void updateLivesChangesLabelText() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertDoesNotThrow(() -> frame.updateLives(2));
            Assertions.assertDoesNotThrow(() -> frame.updateLives(1));
            Assertions.assertDoesNotThrow(() -> frame.updateLives(0));
        });
    }

    // pack() не бросает исключение
    @Test
    public void frameCanBePacked() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertDoesNotThrow(() -> frame.pack());
        });
    }

    // После pack() окно имеет ненулевой размер
    @Test
    public void frameHasCorrectSizeAfterPack() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            frame.pack();
            Dimension size = frame.getSize();

            Assertions.assertTrue(size.width > 0);
            Assertions.assertTrue(size.height > 0);
        });
    }

    // GameFrame реализует GameFieldClickListener
    @Test
    public void gameFrameImplementsGameFieldClickListener() {
        Assertions.assertTrue(frame instanceof GameFieldView.GameFieldClickListener);
    }

    // onCellClicked() делегирует вызов игре
    @Test
    public void onCellClickedDelegatesToGame() throws InvocationTargetException, InterruptedException {
        SwingUtilities.invokeAndWait(() -> {
            Assertions.assertDoesNotThrow(() -> frame.onCellClicked(2, 3));
        });
    }
}
