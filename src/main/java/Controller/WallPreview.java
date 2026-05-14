package Controller;

public class WallPreview {
    public enum Orientation { HORIZONTAL, VERTICAL }

    private int line, col;
    private Orientation orientation;
    private boolean visible = false;
    private boolean playerVisible = false;

    public void update(int line, int col, Orientation orientation) {
        this.line = line;
        this.col = col;
        this.orientation = orientation;
        this.visible = true;
    }

    public void hide() { this.visible = false; }
    public int getLine() { return line; }
    public int getCol() { return col; }
    public Orientation getOrientation() { return orientation; }
    public boolean getVisible() { return visible; }
    public boolean getPlayerVisible() { return playerVisible; }
    public void setPlayerPreview(boolean b){ playerVisible = b; }
}