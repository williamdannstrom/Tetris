
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;


public class Game {
    
    public JPanel drawShape(Graphics g, int[][] shape, int x, int y) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                for (int i = 0; i < shape.length; i++) {
                    for (int j = 0; j < shape[i].length; j++) {
                        if (shape[i][j] == 1) {
                            g.setColor(Color.WHITE);
                            g.fillRect(x + j * 30, y + i * 30, 30, 30);
                        }
                    }
                }
            }
        };
        panel.setPreferredSize(new Dimension(420, 590));
        return panel;
    }

    public void start() throws InterruptedException, IOException {
        
        System.out.println("Game started");
        JFrame frame = new JFrame("Tetris");
        DrawGrid logic = new DrawGrid();
        

        GamePanel gamePanel = new GamePanel(logic);
        
        frame.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_LEFT && logic.canMoveLeft()) {
                    logic.shapeLoc[1]--;
                }
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_RIGHT && logic.canMoveRight()) {
                    logic.shapeLoc[1]++;
                }
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_UP && logic.canRotate(logic.rotateMatrix(logic.currentShape))) {
                    logic.rotatePiece(); 
                }
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_SPACE) {
                    logic.hardDrop();
                }
                if (e.getKeyCode() == java.awt.event.KeyEvent.VK_C) {
                    logic.hold();
                }

                gamePanel.repaint();
            }
        });
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(520, 790);
        frame.setLocationRelativeTo(null);
        frame.setLayout(null);
        frame.setVisible(true);
        JPanel BGpanel = new JPanel();
        BGpanel.setSize(520, 790);
        BGpanel.setBackground(Color.BLUE);
        BGpanel.setLayout(null);
        
        JLabel tetrisLabel = new JLabel("TETRIS");
        tetrisLabel.setForeground(Color.CYAN);
        tetrisLabel.setBounds(160, 10, 80, 30);
        tetrisLabel.setFont(tetrisLabel.getFont().deriveFont(24.0f));
        tetrisLabel.setVisible(true);
        

        JLabel scoreLabel = new JLabel("Score: 0");
        scoreLabel.setForeground(Color.CYAN);
        scoreLabel.setBounds(10, 700, 300, 30);
        scoreLabel.setFont(scoreLabel.getFont().deriveFont(18.0f));
        scoreLabel.setVisible(true);

        JLabel levelLabel = new JLabel("Level: 1");
        levelLabel.setForeground(Color.CYAN);
        levelLabel.setBounds(10, 730, 100, 30);
        levelLabel.setFont(levelLabel.getFont().deriveFont(18.0f));
        levelLabel.setVisible(true);
        

        
        javax.swing.Timer timer = new javax.swing.Timer(600, e -> {

            if (logic.gameOver) {
                ((javax.swing.Timer)e.getSource()).stop();
                showGameOverScreen(frame, logic.score, logic.level);
                return;
            }

            if (logic.animating) {

                logic.animationCounter++;

                if (logic.animationCounter > 1) {

                    int cleared = logic.rowsToClear.size();

                    logic.removeMarkedRows();
                    logic.animating = false;
                    logic.animationCounter = 0;

                    logic.score += cleared * 100;
                    logic.score += cleared * cleared * 50;

                    logic.spawnShape();
                }

                gamePanel.repaint();
                return;
            }

            if (logic.canMoveDown()) {
                logic.shapeLoc[0]++;
            } else {

                logic.lockShape();
                logic.canHold = true;

                int cleared = logic.checkLines();

                if (logic.animating) {
                    gamePanel.repaint();
                    return;
                }

                logic.score += cleared * 100;
                logic.score += cleared * cleared * 50;
                logic.score += 10;

                while (logic.score >= logic.nextLevelScore) {
                    logic.level++;
                    logic.nextLevelScore += 500;
                }

                logic.spawnShape();
            }

            int baseDelay = Math.max(100, 600 - logic.level * 15);

            ((javax.swing.Timer)e.getSource()).setDelay(baseDelay);

            scoreLabel.setText("Score: " + logic.score);
            levelLabel.setText("Level: " + logic.level);
            gamePanel.repaint();
        });

        timer.start();

        gamePanel.setBounds(50, 50, 420, 600);

        BGpanel.add(gamePanel);
        BGpanel.add(tetrisLabel);
        BGpanel.add(scoreLabel);
        BGpanel.add(levelLabel);
        frame.add(BGpanel);
        frame.repaint();
    }
    public void showGameOverScreen(JFrame frame, int score, int level) {
        JPanel panel = new JPanel();
        panel.setLayout(null);
        panel.setBackground(Color.CYAN);

        JLabel gameOverLabel = new JLabel("GAME OVER");
        gameOverLabel.setForeground(Color.RED);
        gameOverLabel.setBounds(120, 50, 200, 40);
        gameOverLabel.setFont(gameOverLabel.getFont().deriveFont(28f));
        panel.add(gameOverLabel);

        JLabel scoreLabel = new JLabel("Score: " + score);
        scoreLabel.setForeground(Color.BLACK);
        scoreLabel.setBounds(140, 120, 200, 30);
        scoreLabel.setFont(scoreLabel.getFont().deriveFont(18.0f));
        panel.add(scoreLabel);

        JLabel levelLabel = new JLabel("Level: " + level);
        levelLabel.setForeground(Color.BLACK);
        levelLabel.setBounds(140, 150, 200, 30);
        levelLabel.setFont(levelLabel.getFont().deriveFont(18.0f));
        panel.add(levelLabel);

        JButton restart = new JButton("Restart");
        restart.setBounds(120, 400, 200, 50);
        panel.add(restart);

        restart.addActionListener(e -> {
            frame.dispose();
            try {
                new Game().start();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        panel.add(restart);
        frame.setContentPane(panel);
        frame.revalidate();
        frame.repaint();

        showHighScores(panel, score);
    }
    public List<String[]> readScores() {
        List<String[]> scores = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader("scores.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                scores.add(line.split(","));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return scores;
    }
    public void writeScores(List<String[]> scores) {
        try (PrintWriter pw = new PrintWriter(new FileWriter("scores.txt"))) {
            for (String[] s : scores) {
                pw.println(String.join(",", s));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public void showHighScores(JPanel panel, int newScore) {
        List<String[]> scores = readScores();

        scores.sort((a, b) -> Integer.parseInt(b[1]) - Integer.parseInt(a[1]));

        boolean isHighScore = scores.size() < 3 ||
            Integer.parseInt(scores.get(scores.size() - 1)[1]) < newScore;

        int y = 200;

        panel.add(new JLabel("Top Scores:")).setBounds(140, y, 200, 30);
        y += 30;

        for (String[] s : scores) {
            JLabel label = new JLabel(s[0] + ": " + s[1]);
            label.setForeground(Color.BLACK);
            label.setBounds(140, y, 200, 30);
            panel.add(label);
            y += 30;
        }

        if (isHighScore) {
            JTextField nameField = new JTextField();
            nameField.setBounds(120, y, 150, 30);
            panel.add(nameField);

            JButton saveButton = new JButton("Save");
            saveButton.setBounds(120, y + 40, 100, 30);
            panel.add(saveButton);

            saveButton.addActionListener(e -> {
                String name = nameField.getText();

                scores.add(new String[]{name, String.valueOf(newScore)});
                scores.sort((a, b) -> Integer.parseInt(b[1]) - Integer.parseInt(a[1]));

                while (scores.size() > 3) {
                    scores.remove(scores.size() - 1);
                }

                writeScores(scores);

                nameField.setEnabled(false);
                saveButton.setEnabled(false);
            });
        }
    }
    
    
}
