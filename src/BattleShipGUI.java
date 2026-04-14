import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class BattleShipGUI extends JFrame {

    private final BattleShipGame game;
    private final BattleShipButton[][] buttons;

    private final JLabel missCounterLabel;
    private final JLabel strikeCounterLabel;
    private final JLabel totalMissLabel;
    private final JLabel totalHitLabel;

    private final JButton playAgainButton;
    private final JButton quitButton;

    public BattleShipGUI() {
        super("Battleship - Single Player");

        game = new BattleShipGame();
        buttons = new BattleShipButton[BattleShipGame.BOARD_SIZE][BattleShipGame.BOARD_SIZE];

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Center: grid
        JPanel gridPanel = new JPanel(new GridLayout(BattleShipGame.BOARD_SIZE, BattleShipGame.BOARD_SIZE));
        ButtonHandler handler = new ButtonHandler();

        for (int r = 0; r < BattleShipGame.BOARD_SIZE; r++) {
            for (int c = 0; c < BattleShipGame.BOARD_SIZE; c++) {
                BattleShipButton btn = new BattleShipButton(r, c);
                btn.setBackground(new Color(173, 216, 230)); // light blue
                btn.addActionListener(handler);
                buttons[r][c] = btn;
                gridPanel.add(btn);
            }
        }

        add(gridPanel, BorderLayout.CENTER);

        // South: status + control buttons
        JPanel statusPanel = new JPanel();
        statusPanel.setLayout(new GridLayout(2, 4));

        missCounterLabel = new JLabel("Misses in a row: 0");
        strikeCounterLabel = new JLabel("Strikes: 0");
        totalMissLabel = new JLabel("Total Misses: 0");
        totalHitLabel = new JLabel("Total Hits: 0");

        statusPanel.add(missCounterLabel);
        statusPanel.add(strikeCounterLabel);
        statusPanel.add(totalMissLabel);
        statusPanel.add(totalHitLabel);

        playAgainButton = new JButton("Play Again");
        quitButton = new JButton("Quit");

        playAgainButton.addActionListener(e -> onPlayAgain());
        quitButton.addActionListener(e -> onQuit());

        statusPanel.add(playAgainButton);
        statusPanel.add(quitButton);

        add(statusPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void onPlayAgain() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to start a new game?",
                "Play Again",
                JOptionPane.YES_NO_OPTION
        );
        if (choice == JOptionPane.YES_OPTION) {
            game.resetGame();
            resetButtons();
            updateStatusLabels();
        }
    }

    private void onQuit() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Do you want to quit?",
                "Quit",
                JOptionPane.YES_NO_OPTION
        );
        if (choice == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    private void resetButtons() {
        for (int r = 0; r < BattleShipGame.BOARD_SIZE; r++) {
            for (int c = 0; c < BattleShipGame.BOARD_SIZE; c++) {
                BattleShipButton btn = buttons[r][c];
                btn.setText("~");
                btn.setEnabled(true);
                btn.setBackground(new Color(173, 216, 230)); // light blue
            }
        }
    }

    private void updateStatusLabels() {
        missCounterLabel.setText("Misses in a row: " + game.getMissCounter());
        strikeCounterLabel.setText("Strikes: " + game.getStrikeCounter());
        totalMissLabel.setText("Total Misses: " + game.getTotalMissCounter());
        totalHitLabel.setText("Total Hits: " + game.getTotalHitCounter());
    }

    private void handleShot(int row, int col, BattleShipButton btn) {
        BattleShipGame.ShotResult result = game.fireAt(row, col);

        // Update button display based on new cell state
        CellState state = game.getCellState(row, col);
        if (state == CellState.HIT) {
            btn.setText("X"); // red X for hit
            btn.setForeground(Color.RED);
        } else if (state == CellState.MISS) {
            btn.setText("M"); // yellow M for miss
            btn.setForeground(Color.ORANGE);
        }
        btn.setEnabled(false);

        updateStatusLabels();

        if (result.hit && result.shipSunk && result.sunkShip != null) {
            JOptionPane.showMessageDialog(
                    this,
                    "You sunk a ship of size " + result.sunkShip.getSize() + "!",
                    "Ship Sunk",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }

        if (result.gameOver) {
            if (game.allShipsSunk()) {
                // WIN
                int choice = JOptionPane.showConfirmDialog(
                        this,
                        "You WIN! Play again?",
                        "Game Over",
                        JOptionPane.YES_NO_OPTION
                );
                if (choice == JOptionPane.YES_OPTION) {
                    game.resetGame();
                    resetButtons();
                    updateStatusLabels();
                } else {
                    // leave board as-is, or exit if you want
                }
            } else {
                // LOSS (3 strikes)
                int choice = JOptionPane.showConfirmDialog(
                        this,
                        "You LOST (3 strikes). Play again?",
                        "Game Over",
                        JOptionPane.YES_NO_OPTION
                );
                if (choice == JOptionPane.YES_OPTION) {
                    game.resetGame();
                    resetButtons();
                    updateStatusLabels();
                } else {
                    // leave board as-is, or exit if you want
                }
            }
        }
    }

    private class ButtonHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (!(e.getSource() instanceof BattleShipButton)) {
                return;
            }
            BattleShipButton btn = (BattleShipButton) e.getSource();
            int row = btn.getRowIndex();
            int col = btn.getColIndex();
            handleShot(row, col, btn);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(BattleShipGUI::new);
    }
}
