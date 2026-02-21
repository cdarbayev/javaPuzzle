import javax.swing.*;
import java.awt.*;

public class GameWindow extends JFrame {
    private JButton[][] buttons;
    private GameLogic logic;

    private JLabel statusLabel;
    private JLabel timerLabel;
    private Timer gameTimer;
    private int secondsPlayed = 0;

    private JPanel gridPanel;

    private final Color COLOR_EMPTY = new Color(220, 220, 220);
    private final Color COLOR_TILE = new Color(255, 255, 255);
    private final Color COLOR_WIN = new Color(88, 255, 88);

    public GameWindow() {
        logic = new GameLogic();

        setTitle("15 Puzzle");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout());

        createMenu();

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        statusLabel = new JLabel("Moves: 0");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 18));

        timerLabel = new JLabel("Time: 00:00");
        timerLabel.setFont(new Font("Arial", Font.BOLD, 18));

        topPanel.add(statusLabel, BorderLayout.WEST);
        topPanel.add(timerLabel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        gridPanel = new JPanel();
        gridPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        gridPanel.setBackground(Color.GRAY);
        add(gridPanel, BorderLayout.CENTER);

        gameTimer = new Timer(1000, e -> {
            if (!logic.isGameFinished()) {
                secondsPlayed++;
                updateTimerLabel();
            }
        });

        startNewGame();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void createMenu() {
        JMenuBar menuBar = new JMenuBar();

        JMenu gameMenu = new JMenu("Game");
        JMenuItem newGameItem = new JMenuItem("New Game");
        newGameItem.addActionListener(e -> startNewGame());
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        gameMenu.add(newGameItem);
        gameMenu.addSeparator();
        gameMenu.add(exitItem);

        JMenu sizeMenu = new JMenu("Size");
        ButtonGroup sizeGroup = new ButtonGroup();

        addSizeMenuItem(sizeMenu, sizeGroup, "3x3 (Easy)", 3);
        addSizeMenuItem(sizeMenu, sizeGroup, "4x4 (Classic)", 4).setSelected(true);
        addSizeMenuItem(sizeMenu, sizeGroup, "5x5 (Hard)", 5);

        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(this, "Project for 18PJ\nChingis Darbayev AIPV",
                "About", JOptionPane.INFORMATION_MESSAGE));

        JMenuItem cheatItem = new JMenuItem("Autosolve");
        cheatItem.setForeground(Color.RED);
        cheatItem.addActionListener(e -> {
            logic.cheatSolve();
            updateButtons();
            handleWin();
        });

        helpMenu.add(aboutItem);
        helpMenu.addSeparator();
        helpMenu.add(cheatItem);

        menuBar.add(gameMenu);
        menuBar.add(sizeMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);
    }

    private JMenuItem addSizeMenuItem(JMenu menu, ButtonGroup group, String title, int size) {
        JRadioButtonMenuItem item = new JRadioButtonMenuItem(title);
        item.addActionListener(e -> {
            logic.setSize(size);
            startNewGame();
        });
        group.add(item);
        menu.add(item);
        return item;
    }

    private void recreateGrid() {
        int size = logic.getSize();
        gridPanel.removeAll();
        gridPanel.setLayout(new GridLayout(size, size, 5, 5));

        buttons = new JButton[size][size];

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                JButton btn = new JButton();
                int fontSize = (size == 5) ? 18 : 24;
                btn.setFont(new Font("Arial", Font.BOLD, fontSize));

                btn.setFocusable(false);
                btn.setFocusPainted(false);

                final int r = i;
                final int c = j;

                btn.addActionListener(e -> {
                    if (logic.isGameFinished()) return;

                    boolean moved = logic.move(r, c);
                    if (moved) {
                        updateButtons();
                        statusLabel.setText("Moves: " + logic.getMoveCount());
                        if (logic.isGameFinished()) handleWin();
                    }
                });

                buttons[i][j] = btn;
                gridPanel.add(btn);
            }
        }

        gridPanel.revalidate();
        gridPanel.repaint();

        setSize(450, 520);
    }

    private void startNewGame() {
        logic.startNewGame();

        recreateGrid();
        updateButtons();

        secondsPlayed = 0;
        updateTimerLabel();
        gameTimer.start();
        statusLabel.setText("Moves: 0");
    }

    private void updateTimerLabel() {
        int min = secondsPlayed / 60;
        int sec = secondsPlayed % 60;
        timerLabel.setText(String.format("Time: %02d:%02d", min, sec));
    }

    private void updateButtons() {
        int size = logic.getSize();
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                int val = logic.getTile(i, j);
                JButton btn = buttons[i][j];

                if (val == 0) {
                    btn.setText("");
                    btn.setBackground(COLOR_EMPTY);
                    btn.setVisible(true);
                } else {
                    btn.setText(String.valueOf(val));
                    btn.setBackground(COLOR_TILE);
                    btn.setVisible(true);
                }
            }
        }
    }

    private void handleWin() {
        gameTimer.stop();
        int size = logic.getSize();

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                buttons[i][j].setBackground(COLOR_WIN);
            }
        }
        statusLabel.setText("Victory!");

        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this,
                    "Puzzle solved!\nMoves: " + logic.getMoveCount() +
                            "\nTime: " + timerLabel.getText().substring(6),
                    "Congratulations", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(GameWindow::new);
    }
}