package View;

import Controller.*;
import Global.*;
import Modele.QuoridorModele;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import Global.*;
import Modele.QuoridorModele;
import Controller.*;

import Structures.*;

public class GameBoard_State_V2{
    private List<MyButton> buttons;
    private Game gameBoard_v2;
    int lastCaseSize = -1;
    private WallPreview wallPreview;
    private QuoridorModele modele;

  private static final int BOARD_SCALE = 21;
  private static final int GRID_DIVISOR = 37;
  private static final int TILE_RATIO = 3;

  private static class BoardGeometry {
      int caseSize;
      int boardSize;
      int margin;
      int tileSize;
      int boardX;
      int boardY;

      BoardGeometry(int caseSize, int screenWidth) {
          this.caseSize     = caseSize;
          this.boardSize    = caseSize * BOARD_SCALE;
          this.margin       = boardSize / GRID_DIVISOR;
          this.tileSize     = margin * TILE_RATIO;
          this.boardX       = (screenWidth / 2) - (boardSize / 5);
          this.boardY       = caseSize/2;
      }
  }

  
  public GameBoard_State_V2(Game game, WallPreview wallprev) {
    this.gameBoard_v2   = game;
    this.buttons        = new ArrayList<>();
    this.wallPreview    = wallprev;
  }

  private void updateButtonsIfNeeded() {
    BoardGeometry geo = new BoardGeometry(gameBoard_v2.getcaseSize(), gameBoard_v2.getWidth());

    if (geo.caseSize != lastCaseSize) {
      lastCaseSize = geo.caseSize;
      buttons.clear(); // delete old button

      buttons.add(new MyButton( gameBoard_v2.getWidth() - (geo.caseSize * 3),
                                (gameBoard_v2.getHeight() - (geo.caseSize * 3)),
                                geo.caseSize * 2,
                                geo.caseSize * 2,
          "?", geo.caseSize, () -> gameBoard_v2.setState(State.GAME_OPTIONS)));

      buttons.add(new MyButton((gameBoard_v2.getWidth() - (geo.caseSize * 3)),
                                geo.caseSize / 2, 
                                geo.caseSize * 2,
                                geo.caseSize * 2,
          "≡", geo.caseSize, () -> gameBoard_v2.setState(State.HELP)));

      buttons.add(new MyButton( geo.caseSize*3,
                                gameBoard_v2.getHeight() / 2,
                                geo.caseSize * 4 + geo.caseSize,
                                geo.caseSize * 2,
                          "UNDO",
                                geo.caseSize,
                                () -> { if (modele != null) {modele.undo(); gameBoard_v2.repaint();} }
                ));

      buttons.add(new MyButton( geo.caseSize*8 + geo.caseSize/2,
                                gameBoard_v2.getHeight() / 2,
                                geo.caseSize * 4 + geo.caseSize/2, 
                                geo.caseSize * 2,
                            "REDO", 
                                geo.caseSize, 
                                () -> { if (modele != null) modele.redo(); }
                        ));

      buttons.add(new MyButton(geo.caseSize*3, 
                               gameBoard_v2.getHeight() / 2 + geo.caseSize * 3,
                               geo.caseSize * 10,
                               geo.caseSize * 3,
          "HINT", geo.caseSize * 2, null));
    }

  }


    public void drawGameBoard_v2(Graphics2D g2d) {
        modele = gameBoard_v2.getGameFile().modele;
        updateButtonsIfNeeded();

        BoardGeometry geo = new BoardGeometry(gameBoard_v2.getcaseSize(), gameBoard_v2.getWidth());
        int posX, posY, rectWidth, rectHeight;

        drawBoard_v2(g2d, geo.boardX, geo.boardY, geo.boardSize, geo.boardSize);

        Stroke original = g2d.getStroke();
        g2d.setStroke(new BasicStroke(5f));

        // draw player's names
        rectWidth = geo.caseSize * 12;
        rectHeight = geo.caseSize * 3;
        posX = (geo.caseSize * 2);
        posY = gameBoard_v2.getHeight() - geo.caseSize * 4;

        String name_P1 = gameBoard_v2.getGameFile().player1Name;
        String name_P2 = gameBoard_v2.getGameFile().player2Name;
        draw_player_name(g2d, posX, posY, rectWidth, rectHeight, Color.BLUE, name_P1);
        posX = posX + (rectWidth / 2 + geo.caseSize + geo.caseSize/10);
        posY = posY + (rectHeight / 3);
        
        // Glowing knowing who plays !
        if(gameBoard_v2.getGameFile().modele.getActivePlayer() == 1){
            gameBoard_v2.drawGlow(g2d, posX+(geo.caseSize/2), posY+((geo.caseSize/3)/2), geo.caseSize, geo.caseSize, 0.5f);
        }

        draw_remaining_walls(g2d, modele.getWallNbP1(), posX, posY, rectWidth,
        rectHeight);
        
        posX = geo.caseSize * 2;
        posY = geo.caseSize * 2;
        draw_player_name(g2d, posX, posY, rectWidth, rectHeight, Color.RED, name_P2);

        posX = posX + (rectWidth / 2 + geo.caseSize + geo.caseSize/10);
        posY += (rectHeight / 3);
        // Glowing knowing who plays !
        if(gameBoard_v2.getGameFile().modele.getActivePlayer() == 2){
            gameBoard_v2.drawGlow(g2d, posX+(geo.caseSize/2), posY+((geo.caseSize/3)/2), geo.caseSize, geo.caseSize, 0.5f);
        }
        draw_remaining_walls(g2d, modele.getWallNbP2(), posX, posY, rectWidth,
                            rectHeight);        

        g2d.setStroke(original);

        if (wallPreview != null) {
            drawWallPreview(g2d, wallPreview, geo.caseSize * 2);
        }

        draw_player(g2d, modele.getLineP1(), modele.getColumnP1(), Color.BLUE);

        draw_player(g2d, modele.getLineP2(), modele.getColumnP2(), Color.RED);
            
        draw_walls(g2d, modele);

        List<Move> moves_list = modele.getValidMoves();
        for(Move mov : moves_list){
            draw_player_preview(g2d, mov);
        }

        for(MyButton button : buttons){
            if(button.getString().equals("?") || button.getString().equals("≡")){
                button.draw_circle(g2d);
            }else{
                button.draw(g2d);
            }
        }
    }

    private void drawBoard_v2(Graphics2D g2d, int posX, int posY, int rectWidth, int rectHeight) {
        BoardGeometry geo = new BoardGeometry(gameBoard_v2.getcaseSize(), gameBoard_v2.getWidth());

        g2d.setColor(new Color(178, 102, 255, 128));
        g2d.fillRect(posX, posY, rectWidth, rectHeight);

        g2d.setColor(new Color(178, 102, 255));
        Stroke original = g2d.getStroke();
        g2d.setStroke(new BasicStroke((geo.caseSize / 4)));
        g2d.drawRect(posX, posY, rectWidth, rectHeight);

        g2d.setStroke(original);

        Color origin = g2d.getColor();
        g2d.setColor(Color.WHITE);
        for (int line = 0; line < 9; line++) {
            for (int column = 0; column < 9; column++) {
            g2d.fillRect((posX + getTilePixel(column, geo.boardSize)),
                (posY + getTilePixel(line, geo.boardSize)),
                geo.tileSize, geo.tileSize);
            }
        }

        g2d.setColor(origin);
        }

    private void draw_player_name(Graphics2D g2d, int posX, int posY, int rectWidth, int rectHeight, Color color, String name){

        Color originColor = g2d.getColor();
        Font originFont = g2d.getFont();
        // space for name
        g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 128));
        g2d.fillRect(posX, posY, rectWidth, rectHeight);
        g2d.setColor(color);
        g2d.drawRect(posX, posY, rectWidth, rectHeight);
        
        // actually 'draw' the name
        g2d.setFont(new Font("Arial", Font.BOLD, rectHeight /2));
        
        FontMetrics fm = g2d.getFontMetrics();
        
        int x = posX + (rectWidth / 20);
        int y = posY + (rectHeight - fm.getHeight()) / 2 + fm.getAscent();
        
        g2d.setColor(Color.WHITE);
        g2d.drawString(name, x, y);

        g2d.setColor(originColor);
        g2d.setFont(originFont);        
    }

    private void draw_remaining_walls(Graphics2D g2d, int remaining_walls, int posX, int posY, int rectWidth,
      int rectHeight) {
    BoardGeometry geo = new BoardGeometry(gameBoard_v2.getcaseSize(), gameBoard_v2.getWidth());

        Stroke origin = g2d.getStroke();

    int wallW = geo.caseSize / 3;
    int wallH = geo.caseSize + (geo.caseSize / 4);
    int fontSize = geo.caseSize;

    g2d.setColor(new Color(220, 200, 0, 180)); // yellow
    g2d.fillRect(posX, posY, wallW, wallH); // first wall

    g2d.fillRect(posX + (geo.caseSize), posY + (geo.caseSize / 2), wallH, wallW); // second wall

    g2d.setColor(Color.YELLOW);
    g2d.setStroke(new BasicStroke(2f));
    g2d.drawRect(posX, posY, wallW, wallH);

    g2d.drawRect(posX + (geo.caseSize), posY + (geo.caseSize / 2), wallH, wallW);

        g2d.setColor(Color.BLACK); //
        g2d.drawLine(posX + wallW + (geo.caseSize / 10), posY + wallH + (geo.caseSize / 10), // line between walls
                posX + (geo.caseSize), posY - geo.caseSize / 10); //

    g2d.setFont(new Font("Arial", Font.BOLD, fontSize)); // text
    FontMetrics fm = g2d.getFontMetrics();
    String text = "x" + remaining_walls;
    int textX = posX + 2 * wallW + (geo.caseSize * 2);
    int textY = posY + (wallH / 3) + (fm.getAscent() / 2);
    g2d.drawString(text, textX, textY);

    g2d.setStroke(origin);
  }

  public void drawWallPreview(Graphics2D g2d, WallPreview preview, int cellSize) {
    if (!preview.getVisible()){
        return;
    }

    BoardGeometry geo = new BoardGeometry(gameBoard_v2.getcaseSize(), gameBoard_v2.getWidth());

    int line = preview.getLine();
    int col = preview.getCol();

    int px, py, wallWidth, wallHeight;

    if (preview.getOrientation() == WallPreview.Orientation.HORIZONTAL) {
      int wallRow = (line + 1) / 2;
      px = geo.boardX + (((col+1) * geo.boardSize) + (col * (3 * geo.boardSize))) / 37; // dunno why this formula is better ;-;
      py = geo.boardY + (((wallRow) * geo.boardSize) + (wallRow * (3 * geo.boardSize))) / 37; // instead of getTilePixel()
      wallWidth = (geo.boardSize * 7) / 37;
      wallHeight = geo.margin;

    } else {
      int wallRow = line / 2;
      px = geo.boardX + (((col+1) * geo.boardSize) + ((col+1) * (3 * geo.boardSize))) / 37; // :/
      py = geo.boardY + getTilePixel(wallRow, geo.boardSize);
      wallWidth = geo.margin;
      wallHeight = (geo.boardSize * 7) / 37;
    }

    g2d.setColor(new Color(255, 255, 0, 150)); // yellow
    g2d.fillRect(px, py, wallWidth, wallHeight);

    Stroke original = g2d.getStroke();
    g2d.setColor(new Color(220, 180, 0, 230));
    g2d.setStroke(new BasicStroke(2f));
    g2d.drawRect(px, py, wallWidth, wallHeight);
    g2d.setStroke(original);
  }

    private void draw_player(Graphics2D g2d, int line, int col, Color color) {
        if (line < 0 || line > 8 || col < 0 || col > 8) {
            return; // invalid position
        }
        BoardGeometry geo = new BoardGeometry(gameBoard_v2.getcaseSize(), gameBoard_v2.getWidth());

        Color original = g2d.getColor();

        int posX = geo.boardX + getTilePixel(col, geo.boardSize);
        int posY = geo.boardY + getTilePixel(line, geo.boardSize);

        g2d.setColor(color);
        g2d.fillOval(posX, posY, geo.tileSize, geo.tileSize);
        g2d.setColor(original);

    }

    private void draw_walls(Graphics2D g2d, QuoridorModele modele){
        int[][] grid = modele.getWalls();
        boolean [][] wallSecondPart = new boolean[modele.getDimension()*2 -1][modele.getDimension()];
        BoardGeometry geo = new BoardGeometry(gameBoard_v2.getcaseSize(), gameBoard_v2.getWidth());

        int px, py, wallWidth, wallHeight;

        for(int i=0 ; i<modele.getDimension()*2-1 ; i++){
            for(int j=0 ; j<modele.getDimension() ; j++){
                if(grid[i][j]!=0&& !wallSecondPart[i][j]){
                    if (i%2 != 0 ) {
                        wallSecondPart[i][j+1] = true;
                        int wallRow = (i + 1) / 2;
                        px = geo.boardX + (((j + 1) * geo.boardSize) + (j * (3 * geo.boardSize))) / 37; // dunno why this formula is better ;-;
                        py = geo.boardY + ((wallRow * geo.boardSize) + (wallRow * (3 * geo.boardSize))) / 37; // instead of getTilePixel()
                        wallWidth = ((geo.boardSize * 7) / 37);
                        wallHeight = geo.margin;

                    } else {
                        int wallRow = i / 2;
                        
                        wallSecondPart[i +2][j] = true;
                        px = geo.boardX + (((j+1) * geo.boardSize) + ((j+1) * (3 * geo.boardSize))) / 37; // :/
                        py = geo.boardY + getTilePixel(wallRow, geo.boardSize);
                        wallWidth = geo.margin;
                        wallHeight = (geo.boardSize * 7) / 37;
                    }

                    g2d.setColor(new Color(220, 180, 0)); // yellow
                    g2d.fillRect(px, py, wallWidth, wallHeight);

                    Stroke original = g2d.getStroke();
                    g2d.setStroke(new BasicStroke(2f));
                    g2d.setColor(new Color(220, 180, 0));
                    g2d.drawRect(px, py, wallWidth, wallHeight);
                    g2d.setStroke(original);
                }
            }
        }
    }

    private int getTilePixel(int index, int boardSize) {
        return ((index + 1) * boardSize) / GRID_DIVISOR + (index * (TILE_RATIO * boardSize)) / GRID_DIVISOR;
    }

    private void draw_player_preview(Graphics2D g2d, Move mov){
        int line = mov.getLine();
        int col = mov.getColumn();
        if (line < 0 || line > 8 || col < 0 || col > 8) {
            return; // invalid position
        }
        BoardGeometry geo = new BoardGeometry(gameBoard_v2.getcaseSize(), gameBoard_v2.getWidth());

        int posX = geo.boardX + getTilePixel(col, geo.boardSize);
        int posY = geo.boardY + getTilePixel(line, geo.boardSize);

        Color original = g2d.getColor();
        g2d.setColor(new Color(200, 200, 200, 150));
        g2d.fillOval(posX+(geo.tileSize/4), posY+(geo.tileSize/4), geo.tileSize/2, geo.tileSize/2);
        g2d.setColor(original);
    }

    public List<MyButton> getButtons() {
        return buttons;
    }

    public void set_modele(QuoridorModele modele){
        this.modele = modele;
    }

}
