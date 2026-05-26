package View;

import java.awt.Color;
import java.awt.Graphics2D;

import Structures.BoardGeometry;

public class VoidBoard {
  private Game board;
  private BoardGeometry geo;
  private GameBoard_State temp;

  public VoidBoard(Game board) {
    this.board = board;
    geo = new BoardGeometry(this.board.getcaseSize(), this.board.getWidth(), this.board.getHeight());
    temp = new GameBoard_State(this.board);
  }

  public void drawVoidBoard(Graphics2D g2d, String nameP1, String nameP2) {
    temp.updateGeometryIfNeeded();
    g2d.drawImage(Images.background, 0,0,board.getWidth(),board.getHeight(), null);
    temp.drawBoard(g2d, geo.boardX, geo.boardY, geo.boardSize, geo.boardSize);
    

    int rectWidth = geo.caseSize * 12;
    int rectHeight = geo.caseSize * 3;
    int posX = (geo.caseSize * 2);
    int posY = board.getHeight() - geo.caseSize * 4;

    temp.draw_player_name(g2d, posX, posY, rectWidth, rectHeight, Color.BLUE, nameP1,false,true);
    posX = geo.caseSize * 2;
    posY = geo.caseSize * 2;
    temp.draw_player_name(g2d, posX, posY, rectWidth, rectHeight, Color.RED, nameP2,false,false);

    g2d.setColor(new Color(0, 0, 0, 75));
    g2d.fillRect(0, 0, board.getWidth(), board.getHeight());
  }
}
