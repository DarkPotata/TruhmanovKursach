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

    /**
     * Точка входа: общий алгоритм в базовом классе, наследники переопределяют handleOpen.
     */
    public final void onOpen(Game game) {
        handleOpen(game);
    }

    protected void handleOpen(Game game) {
        // по умолчанию ничего — Box использует это поведение
    }
}