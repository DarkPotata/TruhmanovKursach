package gameelement;

import gamefield.Game;

public class Box extends GameElement {
    static {
        // Коробка только скрывает число мин в своей клетке; flood-fill не блокирует.
        ElementTraitsRegistry.register(Box.class, ElementTraits.of(false, true));
    }

    @Override
    public void onOpen(Game game) {
    }
}
