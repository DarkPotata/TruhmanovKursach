package gameelement;

import gamefield.Cell;
import gamefield.Game;

public class Wall extends GameElement {
    static {
        // Стена блокирует распространение flood-fill и в своей клетке скрывает число мин вокруг.
        ElementTraitsRegistry.register(Wall.class, ElementTraits.of(true, true));
    }

    @Override
    public void onOpen(Game game) {
        game.getGameField().openAllWalls(game);
    }
}