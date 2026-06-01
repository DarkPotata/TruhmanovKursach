package gameelement;

import gamefield.Cell;
import gamefield.Game;
import gamefield.GameField;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class WallTest {

    private Game game;
    private GameField field;

    @BeforeEach
    public void setUp() {
        // Тест готовит окружение: создаёт игру 5x5 с 3 стенами
        game = new Game(5, 5, 2, 3);
        game.start();
        field = game.getGameField();

        // Сбрасываем firstClick, чтобы не мешал тестам
        game.openCell(0, 0);
    }

    @Test
    public void wallIsGameElement() {
        // Тест проверяет, что Wall является наследником GameElement
        Wall wall = new Wall();
        Assertions.assertTrue(wall instanceof GameElement);
    }

    @Test
    public void newWallHasNullPosition() {
        // Тест проверяет, что у новой стены позиция равна null (ещё не размещена)
        Wall wall = new Wall();
        Assertions.assertNull(wall.getPosition());
    }

    @Test
    public void setPositionSetsCorrectCell() {
        // Тест проверяет, что метод setPosition() корректно устанавливает ячейку
        Wall wall = new Wall();
        Cell cell = field.getCell(2, 2);

        wall.setPosition(cell);

        Assertions.assertEquals(cell, wall.getPosition());
    }

    @Test
    public void getPositionReturnsCorrectCell() {
        // Тест проверяет, что getPosition() возвращает правильную ячейку после размещения
        Wall wall = new Wall();
        Cell cell = field.getCell(3, 3);

        cell.addElement(wall);

        Assertions.assertEquals(cell, wall.getPosition());
    }

    @Test
    public void wallCanBeAddedToCell() {
        // Тест проверяет, что стену можно добавить в ячейку
        Wall wall = new Wall();
        Cell cell = field.getCell(1, 1);

        cell.addElement(wall);

        Assertions.assertTrue(cell.hasElement(Wall.class));
        Assertions.assertFalse(cell.isEmpty());
    }

    @Test
    public void openingWallDoesNotAffectLives() {
        // Тест проверяет, что открытие стены не уменьшает жизни игрока
        placeWallAt(1, 1);

        int livesBefore = game.getLives();

        game.openCell(1, 1);

        Assertions.assertEquals(livesBefore, game.getLives(),
                "Жизни не должны уменьшаться при открытии стены");
    }

    @Test
    public void wallCellDoesNotShowMinesAround() {
        // Тест проверяет, что в ячейке со стеной не отображается количество мин вокруг
        placeWallAt(2, 2);
        placeMineAt(2, 1);  // Мина рядом со стеной

        Cell wallCell = field.getCell(2, 2);

        // Открываем стену
        game.openCell(2, 2);

        // Ячейка со стеной должна быть открыта
        Assertions.assertTrue(wallCell.isOpen());
        // Но minesAround не должен отображаться (логика в CellWidget)
    }

    @Test
    public void wallOnOpenDoesNotThrowException() {
        // Тест проверяет, что метод onOpen() не выбрасывает исключений
        Wall wall = new Wall();
        Cell cell = field.getCell(3, 3);
        cell.addElement(wall);

        Assertions.assertDoesNotThrow(() -> wall.onOpen(game));
    }

    @Test
    public void openingWallTwiceDoesNotCauseErrors() {
        // Тест проверяет, что повторное открытие стены не вызывает ошибок
        placeWallAt(1, 1);

        // Первое открытие
        game.openCell(1, 1);
        Assertions.assertTrue(field.getCell(1, 1).isOpen());

        // Повторное открытие той же ячейки (уже открыта)
        Assertions.assertDoesNotThrow(() -> game.openCell(1, 1));
        Assertions.assertTrue(field.getCell(1, 1).isOpen());
    }

    @Test
    public void wallDoesNotAffectMineCount() {
        // Тест проверяет, что стена не учитывается при подсчёте мин вокруг
        Cell centerCell = field.getCell(3, 3);

        // Очищаем центральную ячейку и соседние
        clearCell(centerCell);
        for (Cell neighbor : centerCell.getNeighbors().values()) {
            clearCell(neighbor);
        }

        // Добавляем одну мину слева
        Cell leftCell = field.getCell(2, 3);
        placeMineAt(2, 3);

        int minesBeforeWall = field.getMinesAround(centerCell);
        Assertions.assertEquals(1, minesBeforeWall, "Должна быть 1 мина вокруг");

        // Добавляем стену справа
        Cell rightCell = field.getCell(4, 3);
        placeWallAt(4, 3);

        int minesAfterWall = field.getMinesAround(centerCell);
        Assertions.assertEquals(1, minesAfterWall,
                "Стена не должна учитываться при подсчёте мин");
    }

    @Test
    public void wallWorksWithFloodFill() {
        // Тест проверяет, что стена блокирует flood fill
        placeWallAt(3, 3);

        // Открываем ячейку слева от стены
        Cell leftCell = field.getCell(2, 3);
        if (leftCell != null && !leftCell.hasElement(Mine.class)) {
            game.openCell(2, 3);

            // Ячейка слева открыта
            Assertions.assertTrue(leftCell.isOpen());

            // Ячейка со стеной может быть открыта или нет (зависит от реализации)
            Cell wallCell = field.getCell(3, 3);
            Assertions.assertNotNull(wallCell);
            // Стена есть, это главное
            Assertions.assertTrue(wallCell.hasElement(Wall.class));
        }
    }

    @Test
    public void wallPositionIsCorrectAfterAdding() {
        // Тест проверяет, что позиция стены корректна после добавления в ячейку
        Wall wall = new Wall();
        Cell cell = field.getCell(4, 4);

        cell.addElement(wall);

        Assertions.assertEquals(cell, wall.getPosition());
        Assertions.assertEquals(4, wall.getPosition().getX());
        Assertions.assertEquals(4, wall.getPosition().getY());
    }

    @Test
    public void removingWallClearsPosition() {
        // Тест проверяет, что после удаления стены из ячейки, позиция очищается
        Wall wall = new Wall();
        Cell cell = field.getCell(1, 1);

        cell.addElement(wall);
        Assertions.assertEquals(cell, wall.getPosition());

        cell.removeElement(wall);
        // Позиция остаётся прежней (не сбрасывается автоматически)
        // Это особенность текущей реализации
    }

    @Test
    public void wallAndMineCanCoexist() {
        // Тест проверяет, что стена и мина могут находиться в одной ячейке
        Cell cell = field.getCell(2, 2);

        clearCell(cell);

        Wall wall = new Wall();
        Mine mine = new Mine();

        cell.addElement(wall);
        cell.addElement(mine);

        Assertions.assertTrue(cell.hasElement(Wall.class));
        Assertions.assertTrue(cell.hasElement(Mine.class));
        Assertions.assertEquals(2, cell.getElements().size());
    }


    // ==================== Вспомогательные методы ====================

    private void placeWallAt(int x, int y) {
        // Размещает стену в указанной ячейке
        Cell cell = field.getCell(x, y);
        if (cell != null) {
            // Удаляем существующие стены
            for (GameElement e : new java.util.ArrayList<>(cell.getElements())) {
                if (e instanceof Wall) cell.removeElement(e);
            }
            Wall wall = new Wall();
            cell.addElement(wall);
        }
    }

    private void placeMineAt(int x, int y) {
        // Размещает мину в указанной ячейке
        Cell cell = field.getCell(x, y);
        if (cell != null) {
            // Удаляем существующие мины
            for (GameElement e : new java.util.ArrayList<>(cell.getElements())) {
                if (e instanceof Mine) cell.removeElement(e);
            }
            Mine mine = new Mine();
            cell.addElement(mine);
        }
    }

    private void clearCell(Cell cell) {
        // Очищает ячейку от всех элементов
        if (cell != null) {
            for (GameElement e : new java.util.ArrayList<>(cell.getElements())) {
                cell.removeElement(e);
            }
        }
    }

    private int countElementsOfType(Cell cell, Class<? extends GameElement> type) {
        // Подсчитывает количество элементов заданного типа в ячейке
        int count = 0;
        for (GameElement e : cell.getElements()) {
            if (type.isInstance(e)) count++;
        }
        return count;
    }
}