package minesweeper;

import gameelement.*;
import gamefield.*;
import java.util.*;

public class Minesweeper {
    private final int width, height;
    private final int mineCount, wallCount, boxCount;
    private final ElementFactory factory;
    private GameField field;
    private final Random random = new Random();

    public Minesweeper(int width, int height, int mineCount, int wallCount, ElementFactory factory) {
        this(width, height, mineCount, wallCount, 3, factory);
    }

    public Minesweeper(int width, int height, int mineCount, int wallCount, int boxCount, ElementFactory factory) {
        this.width = width;
        this.height = height;
        this.mineCount = mineCount;
        this.wallCount = wallCount;
        this.boxCount = boxCount;
        this.factory = factory;
    }

    public void setField(GameField field) {
        this.field = field;
    }

    public void startEquipMines() {
        placeElements("mine", mineCount);
        placeElements("wall", wallCount);
        placeElements("box", boxCount);
    }

    private void placeElements(String type, int count) {
        for (int i = 0; i < count; i++) {
            List<Cell> free = field.getFreeCells();
            if (free.isEmpty()) break;
            Cell cell = free.get(random.nextInt(free.size()));
            GameElement element = factory.createElement(type);
            cell.addElement(element);
        }
    }

    public void moveMineFromCell(Cell cell) {
        Mine mine = null;

        for (GameElement e : new ArrayList<>(cell.getElements())) {
            if (e instanceof Mine) {
                mine = (Mine) e;
                break;
            }
        }

        if (mine != null) {
            cell.removeElement(mine);

            List<Cell> free = field.getFreeCells();
            free.remove(cell);

            if (!free.isEmpty()) {
                Cell newCell = free.get(new Random().nextInt(free.size()));
                newCell.addElement(new Mine());
            }
        }
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }
}