package View;

import Structures.BoardGeometry;
import java.awt.Color;
import java.awt.Graphics2D;

public class VoidBoard {
    private Game board;
    private BoardGeometry geo;
    private GameBoard_State temp;

    public VoidBoard(Game board){
        this.board = board;
        geo = new BoardGeometry(this.board.getcaseSize(), this.board.getWidth());
        temp = new GameBoard_State(this.board);
    }

    public void drawVoidBoard(Graphics2D g2d){
        temp.updateGeometryIfNeeded();
        temp.drawBoard(g2d, geo.boardX, geo.boardY, geo.boardSize, geo.boardSize);

        int rectWidth = geo.caseSize * 12;
        int rectHeight = geo.caseSize * 3;
        int posX = (geo.caseSize * 2);
        int posY = board.getHeight() - geo.caseSize * 4;

        String name_P1 = board.getGameFile().player1Name;
        String name_P2 = board.getGameFile().player2Name;
        temp.draw_player_name(g2d, posX, posY, rectWidth, rectHeight, Color.BLUE, name_P1);
        posX = geo.caseSize * 2;
        posY = geo.caseSize * 2;
        temp.draw_player_name(g2d, posX, posY, rectWidth, rectHeight, Color.RED, name_P2);

        g2d.setColor(new Color(0,0,0,75));
        g2d.fillRect(0, 0, board.getWidth(), board.getHeight());
    }
}
