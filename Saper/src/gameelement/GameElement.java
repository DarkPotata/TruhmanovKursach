package gameelement;

import gamefield.Cell;
import gamefield.Game;

public abstract class GameElement {
    protected Cell position;

    public void setPosition(Cell cell) {
        this.position = cell;
    }

    public Cell getPosition() {
        return position;
    }

    public abstract void onOpen(Game game);
}