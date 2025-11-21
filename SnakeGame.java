import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.LinkedList;
import java.util.Random;

public class SnakeGame extends JPanel implements ActionListener, KeyListener {
    private final int WIDTH = 600;
    private final int HEIGHT = 600;
    private final int DOT_SIZE = 20;
    private final int ALL_DOTS = 900;

    private final LinkedList<Point> snake = new LinkedList<>();
    private Point food;
    private boolean inGame = true;
    private char direction = 'R';
    private Timer timer;
    private int score = 0;

    public SnakeGame() {
        initGame();
        addKeyListener(this);
        setFocusable(true);
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);
    }

    private void initGame() {
        snake.clear();
        snake.add(new Point(100, 100));
        snake.add(new Point(80, 100));
        snake.add(new Point(60, 100));

        generateFood();

        timer = new Timer(140, this);
        timer.start();
    }

    private void generateFood() {
        Random rand = new Random();
        int x = rand.nextInt(WIDTH / DOT_SIZE) * DOT_SIZE;
        int y = rand.nextInt(HEIGHT / DOT_SIZE) * DOT_SIZE;
        food = new Point(x, y);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (inGame) {
            // Рисуем еду
            g.setColor(Color.RED);
            g.fillRect(food.x, food.y, DOT_SIZE, DOT_SIZE);

            // Рисуем змейку
            g.setColor(Color.GREEN);
            for (Point point : snake) {
                g.fillRect(point.x, point.y, DOT_SIZE, DOT_SIZE);
            }

            // Отображаем счет
            g.setColor(Color.WHITE);
            g.drawString("Счет: " + score, 10, 20);
        } else {
            gameOver(g);
        }
    }

    private void gameOver(Graphics g) {
        String msg = "Игра окончена! Счет: " + score;
        g.setColor(Color.WHITE);
        g.drawString(msg, WIDTH / 4, HEIGHT / 2);
    }

    private void move() {
        Point head = snake.getFirst();
        Point newHead = new Point(head);

        switch (direction) {
            case 'U': newHead.y -= DOT_SIZE; break;
            case 'D': newHead.y += DOT_SIZE; break;
            case 'L': newHead.x -= DOT_SIZE; break;
            case 'R': newHead.x += DOT_SIZE; break;
        }

        snake.addFirst(newHead);

        // Проверка съедания еды
        if (newHead.equals(food)) {
            score += 10;
            generateFood();
        } else {
            snake.removeLast();
        }
    }

    private void checkCollision() {
        Point head = snake.getFirst();

        // Столкновение со стенами
        if (head.x < 0 || head.x >= WIDTH || head.y < 0 || head.y >= HEIGHT) {
            inGame = false;
        }

        // Столкновение с собой
        for (int i = 1; i < snake.size(); i++) {
            if (head.equals(snake.get(i))) {
                inGame = false;
                break;
            }
        }

        if (!inGame) {
            timer.stop();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (inGame) {
            move();
            checkCollision();
        }
        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        switch (key) {
            case KeyEvent.VK_UP:
                if (direction != 'D') direction = 'U';
                break;
            case KeyEvent.VK_DOWN:
                if (direction != 'U') direction = 'D';
                break;
            case KeyEvent.VK_LEFT:
                if (direction != 'R') direction = 'L';
                break;
            case KeyEvent.VK_RIGHT:
                if (direction != 'L') direction = 'R';
                break;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {}

    @Override
    public void keyTyped(KeyEvent e) {}

    public static void main(String[] args) {
        JFrame frame = new JFrame("Змейка");
        SnakeGame game = new SnakeGame();
        frame.add(game);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
