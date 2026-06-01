package gamefield;

import gameelement.*;
import java.util.*;

public class Cell {
    private final int x, y;
    private boolean open = false;
    private final List<GameElement> elements = new ArrayList<>();
    private final GameField field;

    public Cell(int x, int y, GameField field) {
        this.x = x;
        this.y = y;
        this.field = field;
    }

    public void addElement(GameElement e) {
        e.setPosition(this);
        elements.add(e);
    }

    public void removeElement(GameElement e) {
        elements.remove(e);
    }

    public boolean hasElement(Class<? extends GameElement> type) {
        for (GameElement e : elements) {
            if (type.isInstance(e)) return true;
        }
        return false;
    }

    public boolean isEmpty() {
        return elements.isEmpty();
    }

    public boolean isOpen() {
        return open;
    }

    public void open(Game game) {
        if (open) return;

        open = true;

        // обработка элементов
        for (GameElement e : new ArrayList<>(elements)) {
            e.onOpen(game);
        }

        // Некоторые элементы (например, Mine и Wall) специально останавливают распространение (flood fill).
        if (ElementTraitsRegistry.anyStopsPropagation(elements)) return;

        int minesAround = field.getMinesAround(this);

        if (minesAround == 0) {
            for (Cell neighbor : getNeighbors().values()) {
                if (!neighbor.isOpen()) {
                    neighbor.open(game);
                }
            }
        }

        if (game.isGameActive()) {
            game.checkWin();
        }
    }

    public void forceOpen(Game game) {
        open = false;
        open(game);
    }

    public int getX() { return x; }
    public int getY() { return y; }

    public List<GameElement> getElements() {
        return Collections.unmodifiableList(elements);
    }

    public Map<Direction, Cell> getNeighbors() {
        Map<Direction, Cell> neighbors = new LinkedHashMap<>();
        Direction[] directions = {
                Direction.north(), Direction.northeast(), Direction.east(), Direction.southeast(),
                Direction.south(), Direction.southwest(), Direction.west(), Direction.northwest()
        };

        for (Direction dir : directions) {
            Cell neighbor = field.getCell(x + dir.getDx(), y + dir.getDy());
            if (neighbor != null) {
                neighbors.put(dir, neighbor);
            }
        }
        return neighbors;
    }
}