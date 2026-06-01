package gamefield;

import gameelement.*;
import java.util.*;

public class GameField {
    private final int width, height;
    private final Cell[][] cells;
    private final Game game;

    public GameField(int width, int height, Game game) {
        this.width = width;
        this.height = height;
        this.game = game;
        this.cells = new Cell[height][width];
        createCells();
    }

    private void createCells() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                cells[y][x] = new Cell(x, y, this);
            }
        }
    }

    public Cell getCell(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) return null;
        return cells[y][x];
    }

    public List<Cell> getAllCells() {
        List<Cell> all = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                all.add(cells[y][x]);
            }
        }
        return all;
    }

    public List<Cell> getFreeCells() {
        List<Cell> free = new ArrayList<>();
        for (Cell cell : getAllCells()) {
            if (cell.isEmpty()) free.add(cell);
        }
        return free;
    }

    public int getMinesAround(Cell cell) {
        int count = 0;
        for (Cell neighbor : cell.getNeighbors().values()) {
            if (neighbor.hasElement(Mine.class)) count++;
        }
        return count;
    }

    public void openAllWalls(Game game) {
        for (Cell cell : getAllCells()) {
            if (cell.hasElement(Wall.class) && !cell.isOpen()) {
                cell.forceOpen(game);
            }
        }
    }

    public boolean allSafeCellsOpened() {
        for (Cell cell : getAllCells()) {
            if (!cell.isOpen() && !cell.hasElement(Mine.class)) {
                return false;
            }
        }
        return true;
    }

    public void revealAllMines() {
        for (Cell cell : getAllCells()) {
            if (cell.hasElement(Mine.class) && !cell.isOpen()) {
                cell.forceOpen(game);
            }
        }
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }
}