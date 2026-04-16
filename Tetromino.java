import java.awt.Color;

public enum Tetromino {
    I(new int[][]{{1,1,1,1}}, Color.CYAN),
    O(new int[][]{{1,1},{1,1}}, Color.YELLOW),
    T(new int[][]{{0,1,0},{1,1,1}}, Color.MAGENTA),
    S(new int[][]{{0,1,1},{1,1,0}}, Color.GREEN),
    Z(new int[][]{{1,1,0},{0,1,1}}, Color.RED),
    J(new int[][]{{1,0,0},{1,1,1}}, Color.BLUE),
    L(new int[][]{{0,0,1},{1,1,1}}, Color.ORANGE);

    public final int[][] shape;
    public final Color color;

    Tetromino(int[][] shape, Color color) {
        this.shape = shape;
        this.color = color;
    }
}