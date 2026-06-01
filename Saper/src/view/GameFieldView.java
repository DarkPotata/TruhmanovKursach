package view;

import gamefield.*;
import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class GameFieldView extends JPanel implements CellWidget.CellClickListener {

    private final GameField field;
    private final GameFieldClickListener gameListener;
    private final Map<Cell, CellWidget> widgets = new HashMap<>();

    public interface GameFieldClickListener {
        void onCellClicked(int x, int y);
        boolean isGameActive();
        int getMinesAround(Cell cell);
    }

    public GameFieldView(GameField field, GameFieldClickListener listener) {
        this.field = field;
        this.gameListener = listener;

        setLayout(new GridLayout(field.getHeight(), field.getWidth(), 2, 2));
        setBackground(new Color(40, 40, 50));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        initWidgets();
    }

    private void initWidgets() {
        widgets.clear();
        removeAll();

        for (Cell cell : field.getAllCells()) {
            CellWidget widget = new CellWidget(cell, this);
            widgets.put(cell, widget);
            add(widget);
        }

        revalidate();
        repaint();
    }

    @Override
    public void onCellClicked(CellWidget widget) {
        Cell cell = widget.getCell();
        gameListener.onCellClicked(cell.getX(), cell.getY());
        refresh();
    }

    @Override
    public boolean isGameActive() {
        return gameListener.isGameActive();
    }

    @Override
    public int getMinesAround(Cell cell) {
        return gameListener.getMinesAround(cell);
    }

    public void refresh() {
        for (CellWidget w : widgets.values()) {
            w.repaint();
        }
    }

    public CellWidget getWidget(Cell cell) {
        return widgets.get(cell);
    }

    public GameField getField() {
        return field;
    }
}