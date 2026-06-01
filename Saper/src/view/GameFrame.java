package view;

import gamefield.Cell;
import gamefield.Game;
import javax.swing.*;
import java.awt.*;

public class GameFrame extends JFrame implements GameFieldView.GameFieldClickListener {

    private final Game game;
    private GameFieldView fieldView;
    private final JLabel livesLabel;

    public GameFrame() {
        super("💣 Сапёр со стенами и жизнями");

        // Создаём игру
        game = new Game(8, 8, 10, 5);
        game.start();

        // Создаём представление поля (передаём себя как слушатель)
        fieldView = new GameFieldView(game.getGameField(), this);

        // Верхняя панель с информацией о жизнях и кнопкой перезапуска
        JPanel topPanel = new JPanel();
        topPanel.setBackground(new Color(60, 60, 70));

        livesLabel = new JLabel("❤️ Жизни: " + game.getLives());
        livesLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        livesLabel.setForeground(Color.WHITE);
        topPanel.add(livesLabel);

        JButton restartButton = new JButton("🔄 Новая игра");
        restartButton.addActionListener(e -> restart());
        topPanel.add(restartButton);

        // Компоновка окна
        setLayout(new BorderLayout());
        add(topPanel, BorderLayout.NORTH);
        add(fieldView, BorderLayout.CENTER);

        // Настройки окна
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);
    }

    // ========== Реализация GameFieldClickListener ==========

    @Override
    public void onCellClicked(int x, int y) {
        boolean wasActive = game.isGameActive();
        game.openCell(x, y);
        updateLives(game.getLives());
        if (wasActive && !game.isGameActive()) {
            showGameOver(game.isWin());
        }
    }

    @Override
    public boolean isGameActive() {
        return game.isGameActive();
    }

    @Override
    public int getMinesAround(Cell cell) {
        return game.getMinesAround(cell);
    }

    // ========== Методы обновления UI ==========

    /**
     * Обновляет отображение игрового поля
     */
    public void refresh() {
        fieldView.refresh();
    }

    /**
     * Обновляет текст с количеством жизней
     */
    public void updateLives(int lives) {
        livesLabel.setText("❤️ Жизни: " + lives);
    }

    private void showGameOver(boolean win) {
        String message = win
                ? "🎉 Победа! Вы открыли все безопасные ячейки!"
                : "💥 Поражение! У вас закончились жизни!";
        JOptionPane.showMessageDialog(this, message);
    }

    /**
     * Перезапускает игру
     */
    private void restart() {
        // Перезапускаем игру (создаётся новое поле)
        game.start();

        // Удаляем старое представление поля
        remove(fieldView);

        // Создаём новое представление для нового поля
        fieldView = new GameFieldView(game.getGameField(), this);

        // Добавляем новое представление
        add(fieldView, BorderLayout.CENTER);

        // Обновляем layout и перерисовываем
        revalidate();
        repaint();

        // Обновляем счётчик жизней
        updateLives(game.getLives());
    }

    /**
     * Точка входа в приложение
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new GameFrame().setVisible(true);
        });
    }
}