package gameelement;

import gamefield.Game;

public class Mine extends GameElement {
    static {
        // Мина блокирует распространение flood-fill и в своей клетке скрывает число мин вокруг.
        ElementTraitsRegistry.register(Mine.class, ElementTraits.of(true, true));
    }

    @Override
    protected void handleOpen(Game game) {
        game.reduceLives();
    }
}