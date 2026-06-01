package view;

import gameelement.*;
import gameelement.Box;
import gamefield.Cell;
import gameelement.ElementTraitsRegistry;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.RenderingHints;
import java.awt.BasicStroke;
import java.awt.Font;
import java.awt.FontMetrics;

public class CellWidget extends JPanel {

    private final Cell cell;
    private final CellClickListener clickListener;

    // Цвета (оставляем вашу старую отрисовку)
    private static final Color BG_CLOSED = new Color(100, 100, 100);
    private static final Color BG_OPENED = new Color(200, 200, 200);
    private static final Color BG_WALL = new Color(139, 90, 43);
    private static final Color BG_BOX = new Color(210, 180, 140);
    private static final Color BG_MINE = new Color(200, 200, 200);
    private static final Color BG_EXPLODED = new Color(255, 100, 100);

    private static final Font FONT_NUMBER = new Font("Segoe UI", Font.BOLD, 22);

    /**
     * Интерфейс для обработки кликов по ячейке
     */
    public interface CellClickListener {
        void onCellClicked(CellWidget widget);
        boolean isGameActive();
        int getMinesAround(Cell cell);
    }

    public CellWidget(Cell cell, CellClickListener listener) {
        this.cell = cell;
        this.clickListener = listener;

        setPreferredSize(new Dimension(55, 55));
        setBackground(BG_CLOSED);

        setBorder(BorderFactory.createRaisedBevelBorder());

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!clickListener.isGameActive()) return;
                clickListener.onCellClicked(CellWidget.this);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                if (clickListener.isGameActive() && !cell.isOpen()) {
                    setBackground(new Color(120, 120, 120));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!cell.isOpen()) {
                    setBackground(BG_CLOSED);
                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        if (!cell.isOpen()) {
            // Закрытая ячейка
            setBackground(BG_CLOSED);
            setBorder(BorderFactory.createRaisedBevelBorder());
            return;
        }

        // Открытая ячейка - плоская граница
        setBorder(BorderFactory.createLineBorder(new Color(120, 120, 120), 1));

        if (cell.hasElement(Mine.class)) {
            setBackground(clickListener.isGameActive() ? BG_EXPLODED : BG_MINE);
            drawMine(g2, w, h);
            return;
        }

        if (cell.hasElement(Wall.class)) {
            setBackground(BG_WALL);
            drawWall(g2, w, h);
            return;
        }

        if (cell.hasElement(Box.class)) {
            setBackground(BG_BOX);
            drawBox(g2, w, h);
            return;
        }

        setBackground(BG_OPENED);

        // Число мин вокруг показываем только если элементы не подавляют отображение.
        if (!ElementTraitsRegistry.anySuppressesMinesAround(cell.getElements())) {
            int mines = clickListener.getMinesAround(cell);
            if (mines > 0) drawNumber(g2, w, h, mines);
        }
    }

    private void drawMine(Graphics2D g2, int w, int h) {
        int centerX = w / 2;
        int centerY = h / 2;
        int radius = Math.min(w, h) / 3;

        g2.setColor(Color.BLACK);
        g2.fillOval(centerX - radius, centerY - radius, radius * 2, radius * 2);

        g2.setColor(new Color(80, 80, 80));
        g2.fillOval(centerX - radius + 3, centerY - radius + 3, radius, radius);

        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(3));
        int spikeLength = radius + 5;

        for (int i = 0; i < 8; i++) {
            double angle = i * Math.PI / 4;
            int x1 = centerX + (int) (Math.cos(angle) * (radius - 2));
            int y1 = centerY + (int) (Math.sin(angle) * (radius - 2));
            int x2 = centerX + (int) (Math.cos(angle) * spikeLength);
            int y2 = centerY + (int) (Math.sin(angle) * spikeLength);
            g2.drawLine(x1, y1, x2, y2);
        }

        g2.setColor(new Color(139, 69, 19));
        g2.fillRect(centerX - 2, centerY - radius - 8, 4, 8);

        g2.setColor(Color.RED);
        g2.fillOval(centerX - 3, centerY - radius - 12, 6, 6);
    }

    private void drawBox(Graphics2D g2, int w, int h) {
        int pad = Math.max(4, Math.min(w, h) / 8);
        int bx = pad;
        int by = pad + 2;
        int bw = w - pad * 2;
        int bh = h - pad * 2 - 4;

        g2.setColor(new Color(160, 120, 70));
        g2.fillRect(bx, by, bw, bh);

        g2.setColor(new Color(120, 85, 45));
        g2.setStroke(new BasicStroke(2));
        g2.drawRect(bx, by, bw, bh);

        g2.setColor(new Color(200, 170, 110));
        int lidH = bh / 4;
        g2.fillRect(bx, by, bw, lidH);
        g2.drawLine(bx, by + lidH, bx + bw, by + lidH);

        g2.setColor(new Color(90, 60, 30));
        g2.setStroke(new BasicStroke(3));
        int cx = bx + bw / 2;
        g2.drawLine(cx - bw / 6, by + lidH / 2, cx + bw / 6, by + lidH / 2);
        g2.drawLine(cx, by + lidH / 2, cx, by + lidH + bh / 5);
    }

    private void drawWall(Graphics2D g2, int w, int h) {
        int brickH = h / 3;
        int brickW1 = w / 2;
        int brickW2 = w / 3;

        g2.setColor(new Color(160, 100, 50));
        g2.fillRect(0, 0, w, h);

        g2.setColor(new Color(120, 70, 30));
        g2.setStroke(new BasicStroke(2));

        g2.drawLine(0, brickH, w, brickH);
        g2.drawLine(0, brickH * 2, w, brickH * 2);

        g2.drawLine(brickW1, 0, brickW1, brickH);
        g2.drawLine(0, brickH, brickW2, brickH);
        g2.drawLine(brickW2 * 2, brickH, w, brickH);
        g2.drawLine(brickW2, brickH * 2, brickW2, h);
        g2.drawLine(brickW1, brickH * 2, brickW1, h);
        g2.drawLine(0, brickH * 2, brickW2, brickH * 2);
    }

    private void drawNumber(Graphics2D g2, int w, int h, int number) {
        g2.setColor(getNumberColor(number));
        g2.setFont(FONT_NUMBER);
        String text = String.valueOf(number);
        FontMetrics fm = g2.getFontMetrics();
        int x = (w - fm.stringWidth(text)) / 2;
        int y = (h - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(text, x, y);
    }

    private Color getNumberColor(int n) {
        switch (n) {
            case 1: return new Color(0, 0, 255);
            case 2: return new Color(0, 128, 0);
            case 3: return new Color(255, 0, 0);
            case 4: return new Color(0, 0, 128);
            case 5: return new Color(128, 0, 0);
            case 6: return new Color(0, 128, 128);
            case 7: return new Color(0, 0, 0);
            case 8: return new Color(128, 128, 128);
            default: return Color.BLACK;
        }
    }

    public Cell getCell() {
        return cell;
    }
}