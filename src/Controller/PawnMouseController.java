package Controller;

import Modele.QuoridorModele;
import Structures.Move;
import Structures.BoardGeometry;
import View.Game;
import View.GameBoard_State;
import Global.State;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class PawnMouseController extends MouseAdapter {

	private final Game game;
	private QuoridorModele modele;
	private GameBoard_State gameBoard;

    private boolean isDragging = false;
    private int dragPixelX, dragPixelY;
    private int hoveredLine, hoveredCol;
    private int pawnLine, pawnCol;

  private BoardGeometry geo;

  public PawnMouseController(Game game) {
    this.game = game;
    game.addMouseListener(this);
    game.addMouseMotionListener(this);
	this.gameBoard = game.get_GameBoard();
    updateGeometry();
  }

  private void updateGeometry() {
    geo = new BoardGeometry(game.getcaseSize(), game.getWidth(), game.getHeight());
  }

  public void set_modele(QuoridorModele modele) {
    this.modele = modele;
  }

  private int[] pixelToCell(int px, int py) {
    int mx = px - geo.boardX;
    int my = py - geo.boardY;

    if (modele == null) {
      return null;
    }

    int dim = modele.getDimension();
    int boardPixel = dim * (geo.tileSize + geo.margin);

    if (mx < 0 || my < 0 || mx > boardPixel || my > boardPixel) {
      return null;
    }

    int col = Math.min(mx / (geo.tileSize + geo.margin), dim - 1);
    int row = Math.min(my / (geo.tileSize + geo.margin), dim - 1);
    return new int[] { row, col };
  }

  private int cellCenterX(int col) {
    return geo.boardX + col * (geo.tileSize + geo.margin) + geo.tileSize / 2;
  }

  private int cellCenterY(int row) {
    return geo.boardY + row * (geo.tileSize + geo.margin) + geo.tileSize / 2;
  }

  private boolean isNearPawn(int mouseX, int mouseY, int pawnLine, int pawnCol) {
    int cx = cellCenterX(pawnCol);
    int cy = cellCenterY(pawnLine);
    int dist = (int) Math.sqrt(Math.pow(mouseX - cx, 2) + Math.pow(mouseY - cy, 2));
    return dist < geo.tileSize;
  }

    @Override
    public void mousePressed(MouseEvent e) {
        if (modele == null || game.getCurrentState() != State.BOARDGAME) return;

    updateGeometry();

        int activePlayer = modele.getActivePlayer();
        pawnLine = (activePlayer == 1) ? modele.getLineP1() : modele.getLineP2();
        pawnCol  = (activePlayer == 1) ? modele.getColumnP1() : modele.getColumnP2();

        int[] cell = pixelToCell(e.getX(), e.getY());
        Move m = null;
        if(cell!=null) {m = new Move(cell[0], cell[1]);}

        if (isNearPawn(e.getX(), e.getY(), pawnLine, pawnCol)) {
            isDragging = true;
            dragPixelX = e.getX();
            dragPixelY = e.getY();
            if (cell != null) {
                hoveredLine = cell[0];
                hoveredCol  = cell[1];
            }
            game.repaint();
        } if (m != null && modele.validTurn(m)){
			gameBoard.set_lastPlayerMove(new Move(getPawnLine(), getPawnCol()));
            modele.playTurn(m);
        }

    }

  @Override
  public void mouseDragged(MouseEvent e) {
    if (!isDragging || modele == null)
      return;

    updateGeometry();
    dragPixelX = e.getX();
    dragPixelY = e.getY();

    int[] cell = pixelToCell(e.getX(), e.getY());
    if (cell != null) {
      hoveredLine = cell[0];
      hoveredCol = cell[1];
    }
    game.repaint();
  }

  @Override
  public void mouseReleased(MouseEvent e) {
    if (!isDragging || modele == null) {
      isDragging = false;
      return;
    }

    updateGeometry();
    int[] cell = pixelToCell(e.getX(), e.getY());

    if (cell != null) {
      int targetLine = cell[0];
      int targetCol = cell[1];
      Move move = new Move(targetLine, targetCol);

      if(modele.validTurn(move)){
		gameBoard.set_lastPlayerMove(new Move(getPawnLine(), getPawnCol()));
		modele.playTurn(move);
      }
    }

    isDragging = false;
    game.repaint();
  }

    public boolean isDragging()   { return isDragging; }
    public int getDragPixelX()    { return dragPixelX; }
    public int getDragPixelY()    { return dragPixelY; }
    public int getHoveredLine()   { return hoveredLine; }
    public int getHoveredCol()    { return hoveredCol; }
    public int getPawnLine()      { return pawnLine; }
    public int getPawnCol()       { return pawnCol; }
}
