package Structures;


public class BoardGeometry {
    public final int BOARD_SCALE = 21;
    public final int GRID_DIVISOR = 37;
    public final int TILE_RATIO = 3;

    public int caseSize;
    public int boardSize;
    public int margin;
    public int tileSize;
    public int boardX;
    public int boardY;

    public BoardGeometry(int caseSize, int screenWidth) {
        this.caseSize     = caseSize;
        this.boardSize    = caseSize * BOARD_SCALE;
        this.margin       = boardSize / GRID_DIVISOR;
        this.tileSize     = boardSize*TILE_RATIO / GRID_DIVISOR;
        this.boardX       = (screenWidth / 2) - (boardSize / 5);
        this.boardY       = caseSize/2;
    }
  }