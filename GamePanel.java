import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JPanel;

class GamePanel extends JPanel {
    DrawGrid logic;

    public GamePanel(DrawGrid logic) {
        this.logic = logic;
        setPreferredSize(new Dimension(420, 590));
        setBackground(Color.BLACK);
    }

    @Override
    protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g;

        int blockSize = 30;

        //Locked blocks
        for (int i = 0; i < logic.grid.length; i++) {
            for (int j = 0; j < logic.grid[i].length; j++) {

                if (logic.grid[i][j] != null) {

                    Color color;

                    if (logic.rowsToClear.contains(i)) {
                        if ((logic.animationCounter % 2) == 0) {
                            color = Color.MAGENTA;
                        } else {
                            color = Color.YELLOW;
                        }
                    } else {
                        color = logic.grid[i][j];
                    }

                    drawBlock(g, j * blockSize, i * blockSize, blockSize, color);
                }
            }
        }
        if (logic.currentShape != null) {
            int ghostRow = logic.getGhostRow();

            for (int i = 0; i < logic.currentShape.length; i++) {
                for (int j = 0; j < logic.currentShape[i].length; j++) {

                    if (logic.currentShape[i][j] == 1) {
                        int x = (logic.shapeLoc[1] + j) * blockSize;
                        int y = (ghostRow + i) * blockSize;

                        float alpha = 0.3f;

                        g2.setComposite(java.awt.AlphaComposite.getInstance(
                            java.awt.AlphaComposite.SRC_OVER, alpha
                        ));

                        drawBlock(g2, x, y, blockSize, logic.currentPiece.color);

                        g2.setComposite(java.awt.AlphaComposite.getInstance(
                            java.awt.AlphaComposite.SRC_OVER, 1f
                        ));
                    }
                }
            }
        }

        //Current piece
        if (logic.currentShape != null) {
            for (int i = 0; i < logic.currentShape.length; i++) {
                for (int j = 0; j < logic.currentShape[i].length; j++) {

                    if (logic.currentShape[i][j] == 1) {
                        int x = (logic.shapeLoc[1] + j) * blockSize;
                        int y = (logic.shapeLoc[0] + i) * blockSize;

                        drawBlock(g, x, y, blockSize, logic.currentPiece.color);
                    }
                }
            }
        }
        int dividerX = 300; //where game board ends

        g.setColor(Color.BLACK);
        g.fillRect(dividerX, 0, getWidth() - dividerX, getHeight());
        g.setColor(Color.WHITE);
        g.drawLine(dividerX, 0, dividerX, getHeight());

        int previewX = 320;
        int previewY = 50;
        int blockSize2 = 20;
        int spacing = 70;

        g.setColor(Color.WHITE);
        g.drawString("NEXT", previewX, previewY - 10);

        int index = 0;

        for (Tetromino piece : logic.nextPieces) {
            int[][] shape = piece.shape;

            int shapeWidth = shape[0].length;
            int offsetX = (4 - shapeWidth) * blockSize2 / 2;

            for (int i = 0; i < shape.length; i++) {
                for (int j = 0; j < shape[i].length; j++) {
                    if (shape[i][j] == 1) {
                        int x = previewX + offsetX + j * blockSize2;
                        int y = previewY + i * blockSize2 + index * spacing;

                        g.setColor(piece.color);
                        drawBlock(g, x, y, blockSize2, piece.color);
                    }
                }
            }

            index++;
        }
        int holdX = 320;
        int holdY = 300;
        int blockSize3 = 20;

        g.setColor(Color.WHITE);
        g.drawString("HOLD", holdX, holdY - 10);

        if (logic.holdPiece != null) {
            int[][] shape = logic.holdPiece.shape;

            int shapeWidth = shape[0].length;
            int offsetX = (4 - shapeWidth) * blockSize3 / 2;

            for (int i = 0; i < shape.length; i++) {
                for (int j = 0; j < shape[i].length; j++) {
                    if (shape[i][j] == 1) {
                        int x = holdX + offsetX + j * blockSize3;
                        int y = holdY + i * blockSize3;

                        drawBlock(g, x, y, blockSize3, logic.holdPiece.color);
                    }
                }
            }
        }
        
    }
    private void drawBlock(Graphics g, int x, int y, int size, Color color) {
        g.setColor(color);
        g.fillRect(x + 1, y + 1, size - 2, size - 2);

        int depth = 3;

        for (int i = 0; i < depth; i++) {
            g.setColor(color.brighter());
            g.drawLine(x + i, y + i, x + size - i - 1, y + i);
            g.drawLine(x + i, y + i, x + i, y + size - i - 1);

            g.setColor(color.darker());
            g.drawLine(x + i, y + size - i - 1, x + size - i - 1, y + size - i - 1); 
            g.drawLine(x + size - i - 1, y + i, x + size - i - 1, y + size - i - 1);
        }
    }
}
