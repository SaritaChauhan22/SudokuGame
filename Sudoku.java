import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Sudoku {
    class Tile extends JButton {
        int r;
        int c;
        Tile(int r, int c) {
            this.r = r;
            this.c = c;
        }
    }

    int boardWidth = 600;
    int boardHeight = 650;

    String[] puzzle = {
        "--74916-5",
        "2---6-3-9",
        "-----7-1-",
        "-586----4",
        "--3----9-",
        "--62--187",
        "9-4-7---2",
        "67-83----",
        "81--45---"
    };

    String[] solution = {
        "387491625",
        "241568379",
        "569327418",
        "758619234",
        "123784596",
        "496253187",
        "934176852",
        "675832941",
        "812945763"
    };

    JFrame frame = new JFrame("Sudoku");
    JLabel textLabel = new JLabel();
    JPanel textPanel = new JPanel();
    JLabel timerLabel = new JLabel();
    JPanel boardPanel = new JPanel();
    JPanel buttonsPanel = new JPanel();

    JButton numSelected = null;
    int errors = 0;

    
    long startTime;            // When game started (in milliseconds)
    Timer timer;               // Swing timer to update elapsed time every second
    int elapsedSeconds = 0;    // Seconds elapsed since start
    int bestTimeSeconds = Integer.MAX_VALUE;  // Best (lowest) time stored; start high


    Sudoku() {
        // frame.setVisible(true);
        frame.setSize(boardWidth, boardHeight);
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());

        textLabel.setFont(new Font("Arial", Font.BOLD, 26));
        textLabel.setHorizontalAlignment(JLabel.CENTER);
        textLabel.setText("Sudoku: 0");

        
        timerLabel.setFont(new Font("Arial", Font.BOLD, 20));
        timerLabel.setHorizontalAlignment(JLabel.CENTER);

        textPanel.setLayout(new BorderLayout());
        textPanel.add(textLabel, BorderLayout.WEST);
        textPanel.add(timerLabel, BorderLayout.EAST);
        frame.add(textPanel, BorderLayout.NORTH);

        boardPanel.setLayout(new GridLayout(9, 9));
        setupTiles();
        frame.add(boardPanel, BorderLayout.CENTER);

        buttonsPanel.setLayout(new GridLayout(2, 9));
        setupButtons();
        frame.add(buttonsPanel, BorderLayout.SOUTH);

        frame.setVisible(true);

        startTimer();
    }

        private void startTimer() {
        elapsedSeconds = 0;
        startTime = System.currentTimeMillis();
        timer = new Timer(1000, e -> {
            elapsedSeconds++;
            updateTimerLabel();
        });
        timer.start();
        updateTimerLabel();
    }


    void updateTimerLabel() {
        String bestTimeStr = (bestTimeSeconds == Integer.MAX_VALUE) ? "__:__" : formatTime(bestTimeSeconds);
        timerLabel.setText("Time : " + formatTime(elapsedSeconds) + " | Best : " + bestTimeStr);
    }

    String formatTime(int totalSeconds) {
        int mins = totalSeconds / 60;
        int secs = totalSeconds % 60;
        return String.format("%02d:%02d", mins, secs);
    }

    void setupTiles() {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                Tile tile = new Tile(r, c);
                char tileChar = puzzle[r].charAt(c);
                if (tileChar != '-') {
                    tile.setFont(new Font("Arial", Font.BOLD, 20));
                    tile.setText(String.valueOf(tileChar));
                    tile.setBackground(new Color(135, 206, 250));
                    tile.setForeground(Color.black); 
                    tile.setEnabled(false);
                }
                else {
                    tile.setFont(new Font("Arial", Font.PLAIN, 20));
                    tile.setBackground(Color.white);
                    tile.setForeground(Color.blue);
                    tile.setEnabled(true);
                }
                if ((r == 2 && c == 2) || (r == 2 && c == 5) || (r == 5 && c == 2) || (r == 5 && c == 5)) {
                    tile.setBorder(BorderFactory.createMatteBorder(1, 1, 5, 5, Color.black));
                }
                else if (r == 2 || r == 5) {
                    tile.setBorder(BorderFactory.createMatteBorder(1, 1, 5, 1, Color.black));
                }
                else if (c == 2 || c == 5) {
                    tile.setBorder(BorderFactory.createMatteBorder(1, 1, 1, 5, Color.black));
                }
                else {
                    tile.setBorder(BorderFactory.createLineBorder(Color.black));
                }
                tile.setFocusable(false);
                boardPanel.add(tile);

                tile.addActionListener(e -> {
                    if (numSelected == null) return;
                    if (!tile.getText().isEmpty()) return;
                    String numSelectedText = numSelected.getText();
                    String tileSolution = String.valueOf(solution[tile.r].charAt(tile.c));
                    if (tileSolution.equals(numSelectedText)) {
                        tile.setText(numSelectedText);

                        // Popup effect on tile
                        Font originalFont = tile.getFont();
                        Font popupFont = originalFont.deriveFont(originalFont.getStyle(), originalFont.getSize() + 8);
                        tile.setFont(popupFont);
                        new javax.swing.Timer(150, ev -> {
                            tile.setFont(originalFont);
                            ((javax.swing.Timer)ev.getSource()).stop();
                        }).start();

                        if (isPuzzleSolved()) {
                            timer.stop();
                            String message = "Congratulations! You solved the puzzle in " + formatTime(elapsedSeconds) + ".";
                            if (elapsedSeconds < bestTimeSeconds) {
                                bestTimeSeconds = elapsedSeconds;
                                message += " This is your new best time!";
                            } else {
                                message += " Best time: " + formatTime(bestTimeSeconds) + ".";
                            }
                            updateTimerLabel();
                            JOptionPane.showMessageDialog(frame, message);
                        }
                    } else {
                        errors++;
                        textLabel.setText("Sudoku: " + errors);
                    }
                });
            }
        }
        boardPanel.revalidate();
        boardPanel.repaint();
    }

        boolean isPuzzleSolved() {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                Component comp = boardPanel.getComponent(r*9 + c);
                if (comp instanceof Tile) {
                    Tile tile = (Tile) comp;
                    String text = tile.getText();
                    if (text.isEmpty()) return false; // Unfilled tile
                    String correct = String.valueOf(solution[r].charAt(c));
                    if (!text.equals(correct)) return false;
                } else {
                    return false; // Should not happen
                }
            }
        }
        return true;
    }

    void setupButtons() {
        buttonsPanel.removeAll();

        // Number buttons 1-9
        for (int i = 1; i <= 9; i++) {
            JButton button = new JButton(String.valueOf(i));
            button.setFont(new Font("Arial", Font.BOLD, 20));
            button.setFocusable(false);
            button.setBackground(Color.white);
            buttonsPanel.add(button);

            button.addActionListener(e -> {
                if (numSelected != null) {
                    numSelected.setBackground(Color.white);
                }
                numSelected = (JButton) e.getSource();
                numSelected.setBackground(new Color(255, 182, 193));
            });
        }

        // Add empty panels for spacing before Clear and Exit buttons
        for (int i = 0; i < 3; i++) {
            JPanel emptyPanel = new JPanel();
            emptyPanel.setOpaque(false);
            buttonsPanel.add(emptyPanel);
        }

        // Clear button
        JButton clearButton = new JButton("Clear");
        clearButton.setFont(new Font("Arial", Font.BOLD, 12));
        clearButton.setFocusable(false);
        clearButton.setBackground(Color.GREEN);  // Green background
        clearButton.setForeground(Color.black);  // White text for visibility
        buttonsPanel.add(clearButton);

        clearButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                for (Component comp : boardPanel.getComponents()) {
                    if (comp instanceof Tile) {
                        Tile tile = (Tile) comp;
                        char puzzleChar = puzzle[tile.r].charAt(tile.c);
                        if (puzzleChar == '-') {
                            tile.setText("");
                        }
                    }
                }
                errors = 0;
                textLabel.setText("Sudoku: 0");
                elapsedSeconds = 0;
                startTime = System.currentTimeMillis();
                timer.restart();
                updateTimerLabel();
            }
        });


        // Exit button
        JButton exitButton = new JButton("Exit");
        exitButton.setFont(new Font("Arial", Font.BOLD, 12));
        exitButton.setFocusable(false);
        exitButton.setBackground(Color.RED);     // Red background
        exitButton.setForeground(Color.black);   // White text for visibility
        buttonsPanel.add(exitButton);

        exitButton.addActionListener(e -> System.exit(0));

        // Add empty panels for spacing (3 panels before, and 4 panels after) to center 2 buttons in 9 columns second row
        for (int i = 0; i < 4; i++) {
            JPanel emptyPanel = new JPanel();
            emptyPanel.setOpaque(false);
            buttonsPanel.add(emptyPanel);
        }

        
        buttonsPanel.revalidate();
        buttonsPanel.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Sudoku::new);
    }
       
}