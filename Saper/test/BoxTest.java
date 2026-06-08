import gameelement.Box;
import gameelement.ElementTraits;
import gameelement.ElementTraitsRegistry;
import gameelement.GameElement;
import gameelement.Mine;
import gameelement.Wall;
import gamefield.Cell;
import gamefield.Game;
import gamefield.GameField;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class BoxTest {

    private Game game;
    private GameField field;

    @BeforeEach
    public void setUp() {
        game = new Game(5, 5, 0, 0, 3);
        game.start();
        field = game.getGameField();
        useFirstClick();
    }

    // Box — наследник GameElement
    @Test
    public void boxIsGameElement() {
        Assertions.assertTrue(new Box() instanceof GameElement);
    }

    // У новой коробки позиция ещё не задана
    @Test
    public void newBoxHasNullPosition() {
        Assertions.assertNull(new Box().getPosition());
    }

    // setPosition / getPosition
    @Test
    public void setPositionAndGetPositionWork() {
        Box box = new Box();
        Cell cell = field.getCell(2, 2);
        box.setPosition(cell);
        Assertions.assertEquals(cell, box.getPosition());
    }

    // Коробку можно положить в ячейку
    @Test
    public void boxCanBeAddedToCell() {
        Box box = new Box();
        Cell cell = field.getCell(1, 1);
        cell.addElement(box);
        Assertions.assertTrue(cell.hasElement(Box.class));
        Assertions.assertEquals(cell, box.getPosition());
    }

    // При старте игры на поле ровно 3 коробки (boxCount = 3)
    @Test
    public void gameStartPlacesThreeBoxes() {
        int boxCount = 0;
        for (Cell cell : field.getAllCells()) {
            if (cell.hasElement(Box.class)) boxCount++;
        }
        Assertions.assertEquals(3, boxCount);
    }

    // Traits: скрывает число мин вокруг, не останавливает flood-fill
    @Test
    public void registeredTraitsSuppressNumberButNotPropagation() {
        ElementTraits traits = ElementTraitsRegistry.traitsFor(new Box());
        Assertions.assertTrue(traits.suppressesMinesAround());
        Assertions.assertFalse(traits.stopsPropagation());
    }

    // Список с коробкой подавляет отображение числа (как в CellWidget)
    @Test
    public void anySuppressesMinesAround_trueWhenBoxInList() {
        List<GameElement> list = new ArrayList<>();
        list.add(new Box());
        Assertions.assertTrue(ElementTraitsRegistry.anySuppressesMinesAround(list));
    }

    // anyStopsPropagation — false, если только коробка
    @Test
    public void anyStopsPropagation_falseWhenOnlyBox() {
        List<GameElement> elements = new ArrayList<>();
        elements.add(new Box());
        Assertions.assertFalse(ElementTraitsRegistry.anyStopsPropagation(elements));
    }

    // Открытие коробки не отнимает жизни
    @Test
    public void openingBoxDoesNotAffectLives() {
        placeBoxAt(2, 2);
        int livesBefore = game.getLives();
        game.openCell(2, 2);
        Assertions.assertEquals(livesBefore, game.getLives());
    }

    // onOpen не бросает исключение
    @Test
    public void onOpenDoesNotThrow() {
        Box box = new Box();
        Cell cell = field.getCell(3, 3);
        cell.addElement(box);
        Assertions.assertDoesNotThrow(() -> box.onOpen(game));
    }

    // Повторное открытие той же клетки безопасно
    @Test
    public void openingBoxTwiceDoesNotCauseErrors() {
        placeBoxAt(1, 1);
        game.openCell(1, 1);
        Assertions.assertDoesNotThrow(() -> game.openCell(1, 1));
        Assertions.assertTrue(field.getCell(1, 1).isOpen());
    }

    // Коробка не мешает подсчёту мин в соседних клетках
    @Test
    public void boxDoesNotAffectMineCountInNeighborCells() {
        Cell center = field.getCell(2, 2);
        clearCell(center);
        for (Cell n : center.getNeighbors().values()) {
            clearCell(n);
        }
        placeMineAt(1, 2);
        placeBoxAt(3, 2);
        Assertions.assertEquals(1, field.getMinesAround(center));
    }

    // С коробкой flood-fill из соседней пустой клетки может открыть клетку с коробкой
    @Test
    public void boxDoesNotBlockFloodFillFromNeighbor() {
        placeBoxAt(2, 2);
        clearCell(field.getCell(2, 1));
        game.openCell(2, 1);
        if (field.getMinesAround(field.getCell(2, 1)) == 0) {
            Assertions.assertTrue(field.getCell(2, 2).isOpen(),
                    "При 0 мин рядом сосед с коробкой тоже открывается");
        }
    }

    // Открытие клетки только с коробкой и 0 мин вокруг — открывает соседей
    @Test
    public void openingBoxCellWithZeroMinesAroundSpreadsToNeighbors() {
        Cell boxCell = field.getCell(2, 2);
        clearCell(boxCell);
        for (Cell n : boxCell.getNeighbors().values()) {
            clearCell(n);
        }
        placeBoxAt(2, 2);
        game.openCell(2, 2);
        Cell neighbor = field.getCell(2, 1);
        if (neighbor != null && field.getMinesAround(boxCell) == 0) {
            Assertions.assertTrue(neighbor.isOpen());
        }
    }

    private void useFirstClick() {
        Cell cell = field.getCell(0, 0);
        Assertions.assertNotNull(cell);
        clearCell(cell);
        cell.addElement(new Wall());
        game.openCell(0, 0);
    }

    private void placeBoxAt(int x, int y) {
        Cell cell = field.getCell(x, y);
        if (cell == null) return;
        for (GameElement e : new ArrayList<>(cell.getElements())) {
            if (e instanceof Box) cell.removeElement(e);
        }
        cell.addElement(new Box());
    }

    private void placeMineAt(int x, int y) {
        Cell cell = field.getCell(x, y);
        if (cell == null) return;
        for (GameElement e : new ArrayList<>(cell.getElements())) {
            if (e instanceof Mine) cell.removeElement(e);
        }
        cell.addElement(new Mine());
    }

    private void clearCell(Cell cell) {
        if (cell == null) return;
        for (GameElement e : new ArrayList<>(cell.getElements())) {
            cell.removeElement(e);
        }
    }
}
