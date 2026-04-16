
import java.awt.Color;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;


public class DrawGrid {
    public int score = 0;
    public int level = 1;
    public int animationCounter = 0;
    public boolean gameOver = false;
    public int nextLevelScore = 500;
    public Tetromino holdPiece = null;
    public boolean canHold = true;
    public List<Integer> rowsToClear = new ArrayList<>();
    public LinkedList<Tetromino> nextPieces = new LinkedList<>();
    public boolean animating = false;
    Color[][] grid = new Color[20][10];
    Tetromino currentPiece;
    int[][] currentShape;
    int[] shapeLoc = {0, 4};

   public Tetromino getRandomTetromino() {
        int rand = (int)(Math.random() * 7);

        switch (rand) {
            case 0: return Tetromino.I;
            case 1: return Tetromino.O;
            case 2: return Tetromino.T;
            case 3: return Tetromino.S;
            case 4: return Tetromino.Z;
            case 5: return Tetromino.J;
            case 6: return Tetromino.L;
            default: return Tetromino.O;
        }
    }
    public void spawnShape() {
        currentPiece = nextPieces.removeFirst();
        currentShape = currentPiece.shape;
        nextPieces.add(getRandomTetromino());

        shapeLoc[0] = 0;
        shapeLoc[1] = 4;

        if (!canPlaceShape()) {
            Sound.play("gameover.wav");
            gameOver = true;
        }
    }
    public void lockShape() {
        for (int i = 0; i < currentShape.length; i++) {
            for (int j = 0; j < currentShape[i].length; j++) {
                if (currentShape[i][j] == 1) {
                    int row = shapeLoc[0] + i;
                    int col = shapeLoc[1] + j;

                    grid[row][col] = currentPiece.color;
                }
            }
        }
    }

    public DrawGrid() throws InterruptedException, IOException {
        for (int i = 0; i < 3; i++) {
            nextPieces.add(getRandomTetromino());
        }
        spawnShape();
    }
    public boolean canMoveLeft() {
        for (int i = 0; i < currentShape.length; i++) {
            for (int j = 0; j < currentShape[i].length; j++) {

                if (currentShape[i][j] == 1) {
                    int row = shapeLoc[0] + i;
                    int newCol = shapeLoc[1] + j - 1;

                    if (newCol < 0) {
                        return false;
                    }
                    if (grid[row][newCol] != null) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
    public boolean canMoveRight() {
        for (int i = 0; i < currentShape.length; i++) {
            for (int j = 0; j < currentShape[i].length; j++) {

                if (currentShape[i][j] == 1) {
                    int row = shapeLoc[0] + i;
                    int newCol = shapeLoc[1] + j + 1;

                    if (newCol >= grid[0].length) {
                        return false;
                    }
                    if (grid[row][newCol] != null) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
    public boolean canMoveDown() {
    for (int i = 0; i < currentShape.length; i++) {
        for (int j = 0; j < currentShape[i].length; j++) {

            if (currentShape[i][j] == 1) {
                int newRow = shapeLoc[0] + i + 1;
                int col = shapeLoc[1] + j;

                if (newRow >= grid.length) {
                    return false;
                }

                if (grid[newRow][col] != null) {
                    return false;
                }
            }
        }
    }
    return true;
}

    public void draw() {
        System.out.println("-------------------");
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[i].length; j++) {

                if (grid[i][j] != null || isShapeHere(i, j)) {
                    System.out.print("o ");
                } else {
                    System.out.print(". ");
                }
            }
            System.out.println();
        }
    }
    public void tick() throws InterruptedException, IOException {
        spawnShape();

        while (true) {
            if (canMoveDown()) {
                shapeLoc[0]++;
            } else {
                lockShape();
                spawnShape();
            }
            Thread.sleep(300 + (level - 1) * 50);
        }
    }

    public void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    private boolean isShapeHere(int gridRow, int gridCol) {
        for (int i = 0; i < currentShape.length; i++) {
            for (int j = 0; j < currentShape[i].length; j++) {
                
                if (currentShape[i][j] == 1) {
                    int shapeRow = shapeLoc[0] + i;
                    int shapeCol = shapeLoc[1] + j;

                    if (gridRow == shapeRow && gridCol == shapeCol) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    public int checkLines() {
        rowsToClear.clear();

        for (int i = 0; i < grid.length; i++) {
            boolean full = true;

            for (int j = 0; j < grid[i].length; j++) {
                if (grid[i][j] == null) {
                    full = false;
                    break;
                }
            }

            if (full) {
                rowsToClear.add(i);
            }
        }

        if (!rowsToClear.isEmpty()) {
            animating = true;
            Sound.play("clearline.wav");
        }

        return rowsToClear.size();
    }
    public void removeMarkedRows() {
        for (int row : rowsToClear) {
            removeRow(row);
        }
        rowsToClear.clear();
        animating = false;
    }
    public void removeRow(int row) {
        for (int i = row; i > 0; i--) {
            for (int j = 0; j < grid[i].length; j++) {
                grid[i][j] = grid[i - 1][j];
            }
        }
        for (int j = 0; j < grid[0].length; j++) {
            grid[0][j] = null;
        }
    }
    private boolean canPlaceShape() {
        for (int i = 0; i < currentShape.length; i++) {
            for (int j = 0; j < currentShape[i].length; j++) {

                if (currentShape[i][j] == 1) {
                    int row = shapeLoc[0] + i;
                    int col = shapeLoc[1] + j;

                    if (grid[row][col] != null) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
    public int[][] rotateMatrix(int[][] shape) {
        int rows = shape.length;
        int cols = shape[0].length;

        int[][] rotated = new int[cols][rows];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                rotated[j][rows - 1 - i] = shape[i][j];
            }
        }

        return rotated;
    }
    public boolean canRotate(int[][] rotatedShape) {
        for (int i = 0; i < rotatedShape.length; i++) {
            for (int j = 0; j < rotatedShape[i].length; j++) {

                if (rotatedShape[i][j] == 1) {
                    int row = shapeLoc[0] + i;
                    int col = shapeLoc[1] + j;

                    if (row < 0 || row >= grid.length ||
                        col < 0 || col >= grid[0].length) {
                        return false;
                    }
                    if (grid[row][col] != null) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
    public void rotatePiece() {
        int[][] rotated = rotateMatrix(currentShape);

        int originalCol = shapeLoc[1];

        if (currentPiece == Tetromino.I) {
            shapeLoc[1] -= 1;
        }

        if (canRotate(rotated)) {
            currentShape = rotated;
            Sound.play("rotate.wav");

        } else if (canRotateAtOffset(rotated, -1)) {
            shapeLoc[1]--; 
            currentShape = rotated;
            Sound.play("rotate.wav");

        } else if (canRotateAtOffset(rotated, 1)) {
            shapeLoc[1]++;
            currentShape = rotated;
            Sound.play("rotate.wav");
        }else {
            shapeLoc[1] = originalCol;
        }
    }
    private boolean canRotateAtOffset(int[][] shape, int colOffset) {
        for (int i = 0; i < shape.length; i++) {
            for (int j = 0; j < shape[i].length; j++) {

                if (shape[i][j] == 1) {
                    int row = shapeLoc[0] + i;
                    int col = shapeLoc[1] + j + colOffset;

                    if (row < 0 || row >= grid.length ||
                        col < 0 || col >= grid[0].length) {
                        return false;
                    }
                    if (grid[row][col] != null) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
    public void hardDrop() {
        int dropDistance = 0;
        while (canMoveDown()) {
            shapeLoc[0]++;
            dropDistance++;
        }
        score += dropDistance * 2;

        lockShape();
        canHold = true;
        Sound.play("drop.wav");
        int cleared = checkLines();
        score += cleared * 100;
        score += cleared * cleared * 50;
        score += 10;

        while (score >= nextLevelScore) {
            level++;
            nextLevelScore += 300;
        }

        spawnShape();
    }
    public void hold() {
        if (!canHold) return;

        if (holdPiece == null) {
            holdPiece = currentPiece;
            spawnShape();
        } else {
            Tetromino temp = currentPiece;
            currentPiece = holdPiece;
            holdPiece = temp;

            currentShape = currentPiece.shape;

            shapeLoc[0] = 0;
            shapeLoc[1] = 4;

            if (!canPlaceShape()) {
                gameOver = true;
            }
        }

        canHold = false;
    }
    public int getGhostRow() {
        int ghostRow = shapeLoc[0];

        while (true) {
            boolean canMove = true;

            for (int i = 0; i < currentShape.length; i++) {
                for (int j = 0; j < currentShape[i].length; j++) {

                    if (currentShape[i][j] == 1) {
                        int newRow = ghostRow + i + 1;
                        int col = shapeLoc[1] + j;

                        if (newRow >= grid.length || grid[newRow][col] != null) {
                            canMove = false;
                            break;
                        }
                    }
                }
                if (!canMove) break;
            }

            if (!canMove) break;

            ghostRow++;
        }

        return ghostRow;
    }
}
