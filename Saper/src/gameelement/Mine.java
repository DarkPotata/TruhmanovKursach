package gameelement;

import gamefield.Cell;
import gamefield.Game;

public class Mine extends GameElement {
    static {
        // Мина блокирует распространение flood-fill и в своей клетке скрывает число мин вокруг.
        ElementTraitsRegistry.register(Mine.class, ElementTraits.of(true, true));
    }

    @Override
    public void onOpen(Game game) {
        game.reduceLives();

        if (game.getLives() == 0) {
            game.gameOver(false);
        }
    }
}