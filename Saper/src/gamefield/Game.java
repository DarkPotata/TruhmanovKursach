package gamefield;

import gameelement.*;
import minesweeper.*;

public class Game {
    private GameField field;
    private final Minesweeper minesweeper;
    private int lives = 3;
    private boolean gameActive = false;
    private boolean firstClick = true;
    private boolean win = false;

    public Game(int width, int height, int mineCount, int wallCount) {
        this(width, height, mineCount, wallCount, 3);
    }

    public Game(int width, int height, int mineCount, int wallCount, int boxCount) {
        ElementFactory factory = new ElementFactory();
        this.minesweeper = new Minesweeper(width, height, mineCount, wallCount, boxCount, factory);
        this.field = new GameField(width, height, this);
    }

    public void start() {
        field = new GameField(minesweeper.getWidth(), minesweeper.getHeight(), this);
        minesweeper.setField(field);
        minesweeper.startEquipMines();
        lives = 3;
        gameActive = true;
        firstClick = true;
        win = false;
    }

    public void openCell(int x, int y) {
        if (!gameActive) return;

        Cell cell = field.getCell(x, y);
        if (cell == null || cell.isOpen()) return;

        // Безопасный первый клик: если первый клик попал на мину — просто удаляем её из клетки
        if (firstClick) {
            firstClick = false;
            if (cell.hasElement(Mine.class)) {
                // Находим и удаляем мину из ячейки
                Mine mineToRemove = null;
                for (GameElement e : cell.getElements()) {
                    if (e instanceof Mine) {
                        mineToRemove = (Mine) e;
                        break;
                    }
                }
                if (mineToRemove != null) {
                    cell.removeElement(mineToRemove);
                }
            }
        }

        // Открываем ячейку
        cell.open(this);
    }

    public void reduceLives() {
        if (!gameActive) return;

        if (lives > 0) {
            lives--;
        }

        if (lives == 0) {
            gameOver(false);
        }
    }

    public int getLives() {
        return lives;
    }

    public void gameOver(boolean win) {
        if (!gameActive) return;

        gameActive = false;
        this.win = win;

        if (!win) {
            field.revealAllMines();
        }
    }

    public void checkWin() {
        if (field.allSafeCellsOpened()) {
            gameOver(true);
        }
    }

    public GameField getGameField() {
        return field;
    }

    public boolean isGameActive() {
        return gameActive;
    }

    public boolean isWin() {
        return win;
    }

    public int getMinesAround(Cell cell) {
        return field.getMinesAround(cell);
    }
}