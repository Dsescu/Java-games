import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class Game2048 extends JFrame {

    private static final int BOARD_SIZE = 4;  // 4x4 grid
    private static final int TILE_DIMENSION = 100;
    private static final int SPACING = 10;
    private static final Font TEXT_FONT = new Font("Verdana", Font.BOLD, 26);

    private final Cell[][] board;
    private boolean moved;
    private boolean isGameFinished;

    public Game2048() {
        board = new Cell[BOARD_SIZE][BOARD_SIZE];
        setTitle("2048 Challenge");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(BOARD_SIZE * TILE_DIMENSION + (BOARD_SIZE + 1) * SPACING,
                BOARD_SIZE * TILE_DIMENSION + (BOARD_SIZE + 1) * SPACING + 50);
        setLocationRelativeTo(null);
        setResizable(false);

        initializeGame();

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (!isGameFinished) {
                    switch (e.getKeyCode()) {
                        case KeyEvent.VK_UP -> handleMove(Direction.UP);
                        case KeyEvent.VK_DOWN -> handleMove(Direction.DOWN);
                        case KeyEvent.VK_LEFT -> handleMove(Direction.LEFT);
                        case KeyEvent.VK_RIGHT -> handleMove(Direction.RIGHT);
                    }
                }
                repaint();
            }
        });
    }

    private void initializeGame() {
        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int c = 0; c < BOARD_SIZE; c++) {
                board[r][c] = new Cell();
            }
        }
        addRandomTile();
        addRandomTile();
    }

    private void handleMove(Direction direction) {
        moved = false;

        switch (direction) {
            case UP -> moveUp();
            case DOWN -> moveDown();
            case LEFT -> moveLeft();
            case RIGHT -> moveRight();
        }

        if (moved) {
            addRandomTile();
            if (checkGameOver()) {
                isGameFinished = true;
            }
        }
    }

    private void moveUp() {
        for (int col = 0; col < BOARD_SIZE; col++) {
            Cell[] colData = new Cell[BOARD_SIZE];
            for (int row = 0; row < BOARD_SIZE; row++) {
                colData[row] = board[row][col];
            }
            moved |= mergeCells(colData);
            for (int row = 0; row < BOARD_SIZE; row++) {
                board[row][col] = colData[row];
            }
        }
    }

    private void moveDown() {
        for (int col = 0; col < BOARD_SIZE; col++) {
            Cell[] colData = new Cell[BOARD_SIZE];
            for (int row = 0; row < BOARD_SIZE; row++) {
                colData[row] = board[BOARD_SIZE - 1 - row][col];
            }
            moved |= mergeCells(colData);
            for (int row = 0; row < BOARD_SIZE; row++) {
                board[BOARD_SIZE - 1 - row][col] = colData[row];
            }
        }
    }

    private void moveLeft() {
        for (int row = 0; row < BOARD_SIZE; row++) {
            Cell[] rowData = board[row];
            moved |= mergeCells(rowData);
        }
    }

    private void moveRight() {
        for (int row = 0; row < BOARD_SIZE; row++) {
            Cell[] rowData = new Cell[BOARD_SIZE];
            for (int col = 0; col < BOARD_SIZE; col++) {
                rowData[col] = board[row][BOARD_SIZE - 1 - col];
            }
            moved |= mergeCells(rowData);
            for (int col = 0; col < BOARD_SIZE; col++) {
                board[row][BOARD_SIZE - 1 - col] = rowData[col];
            }
        }
    }

    private boolean mergeCells(Cell[] cells) {
        boolean hasChanged = false;
        int[] filtered = Arrays.stream(cells).mapToInt(Cell::getNumber).filter(n -> n != 0).toArray();
        List<Integer> combined = new ArrayList<>();

        for (int i = 0; i < filtered.length; i++) {
            if (i < filtered.length - 1 && filtered[i] == filtered[i + 1]) {
                combined.add(filtered[i] * 2);
                i++;
            } else {
                combined.add(filtered[i]);
            }
        }

        while (combined.size() < cells.length) {
            combined.add(0);
        }

        for (int i = 0; i < cells.length; i++) {
            if (cells[i].getNumber() != combined.get(i)) {
                hasChanged = true;
            }
            cells[i].setNumber(combined.get(i));
        }

        return hasChanged;
    }

    private void addRandomTile() {
        List<Point> emptyCells = new ArrayList<>();
        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int c = 0; c < BOARD_SIZE; c++) {
                if (board[r][c].isEmpty()) {
                    emptyCells.add(new Point(r, c));
                }
            }
        }
        if (!emptyCells.isEmpty()) {
            Point point = emptyCells.get(new Random().nextInt(emptyCells.size()));
            board[point.x][point.y].setNumber(Math.random() < 0.9 ? 2 : 4);
        }
    }

    private boolean checkGameOver() {
        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int c = 0; c < BOARD_SIZE; c++) {
                if (board[r][c].isEmpty()) return false;
                if (r > 0 && board[r][c].getNumber() == board[r - 1][c].getNumber()) return false;
                if (c > 0 && board[r][c].getNumber() == board[r][c - 1].getNumber()) return false;
            }
        }
        return true;
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int c = 0; c < BOARD_SIZE; c++) {
                int x = SPACING + c * (TILE_DIMENSION + SPACING);
                int y = SPACING + r * (TILE_DIMENSION + SPACING) + 50;
                board[r][c].drawTile(g2, x, y, TILE_DIMENSION);
            }
        }

        if (isGameFinished) {
            g2.setColor(new Color(100, 100, 100, 180));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Verdana", Font.BOLD, 45));
            g2.drawString("Game Over!", getWidth() / 4, getHeight() / 2);
        }
    }

    private enum Direction {
        UP, DOWN, LEFT, RIGHT
    }

    private static class Cell {
        private int number;

        public int getNumber() { return number; }
        public void setNumber(int num) { this.number = num; }
        public boolean isEmpty() { return number == 0; }

        public void drawTile(Graphics2D g, int x, int y, int size) {
            g.setColor(number == 0 ? Color.GRAY : getColorForValue());
            g.fillRect(x, y, size, size);

            if (number != 0) {
                g.setColor(Color.BLACK);
                String value = String.valueOf(number);
                FontMetrics fm = g.getFontMetrics(TEXT_FONT);
                int textWidth = fm.stringWidth(value);
                int textHeight = fm.getAscent();
                g.setFont(TEXT_FONT);
                g.drawString(value, x + (size - textWidth) / 2, y + (size + textHeight) / 2 - 5);
            }
        }

        private Color getColorForValue() {
            return switch (number) {
                case 2 -> new Color(0xF8F9FA);
                case 4 -> new Color(0xE9ECEF);
                case 8 -> new Color(0xDEE2E6);
                case 16 -> new Color(0xCED4DA);
                case 32 -> new Color(0xADB5BD);
                default -> new Color(0x6C757D);
            };
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Game2048 game = new Game2048();
            game.setVisible(true);
        });
    }
}
