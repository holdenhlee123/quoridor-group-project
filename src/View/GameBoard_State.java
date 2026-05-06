package View;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import Global.*;

import Controller.*;

public class GameBoard_State {
    private List<MyButton> buttons;
    private Game gameBoard;
    int lastCaseSize = -1;

  private WallPreview wallPreview;

  private static final int BOARD_SCALE = 18;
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
          this.caseSize = caseSize;
          this.boardSize = caseSize * BOARD_SCALE;
          this.margin = boardSize / GRID_DIVISOR;
          this.tileSize = margin * TILE_RATIO;
          this.boardX = (screenWidth / 2) - (boardSize / 2);
          this.boardY = caseSize * 2 + caseSize / 5;
      }
  }

  
  public GameBoard_State(Game game, WallPreview wallprev) {
    this.gameBoard = game;
    this.buttons = new ArrayList<>();
    this.wallPreview = wallprev;
  }

  private void updateButtonsIfNeeded() {
    BoardGeometry geo = new BoardGeometry(gameBoard.getcaseSize(), gameBoard.getWidth());
    
    if (geo.caseSize != lastCaseSize) {
      lastCaseSize = geo.caseSize;
      buttons.clear(); // delete old button

      buttons.add(new MyButton(geo.caseSize / 2, geo.caseSize / 2, geo.caseSize * 2, geo.caseSize * 2,
          "≡", 50, () -> gameBoard.setState(State.GAME_OPTIONS)));

      buttons.add(new MyButton((gameBoard.getWidth() - (geo.caseSize * 3)),
          geo.caseSize / 2, geo.caseSize * 2, geo.caseSize * 2,
          "?", 50, () -> gameBoard.setState(State.HELP)));

      buttons.add(new MyButton(geo.caseSize * 3, gameBoard.getHeight() - (geo.caseSize * 3),
          geo.caseSize * 2, geo.caseSize * 2,
          "<", 50, null));

      buttons.add(new MyButton(geo.caseSize * 6, gameBoard.getHeight() - (geo.caseSize * 3),
          geo.caseSize * 2, geo.caseSize * 2,
          ">", 50, null));

      buttons.add(new MyButton(gameBoard.getWidth() - (geo.caseSize * 5),
          (gameBoard.getHeight() - (geo.caseSize * 4)),
          geo.caseSize * 3, geo.caseSize * 3,
          "AI's HELP", 20, null));
    }

  }

  public void drawGameBoard(Graphics2D g2d) {
    updateButtonsIfNeeded();

    BoardGeometry geo = new BoardGeometry(gameBoard.getcaseSize(), gameBoard.getWidth());
    int posX, posY, rectWidth, rectHeight;

    drawBoard(g2d, geo.boardX, geo.boardY, geo.boardSize, geo.boardSize);

    Stroke original = g2d.getStroke();
    g2d.setStroke(new BasicStroke(5f));

    // draw player's names
    rectWidth = geo.caseSize * 10;
    rectHeight = geo.caseSize * 2;
    posX = (gameBoard.getWidth() / 2) - (rectWidth / 2);
    posY = 0;
    
    // V2 
    // draw_remaining_walls_V2(g2d, 10, posX + (rectWidth + geo.caseSize / 2),
    // posY + (rectHeight / 4), rectWidth, rectHeight);

    String name_P1 = gameBoard.getGameFile().player1Name;
    String name_P2 = gameBoard.getGameFile().player2Name;
    draw_player_name(g2d, posX, posY, rectWidth, rectHeight, Color.RED, name_P2);

    posY = gameBoard.getHeight() - rectHeight;
    draw_player_name(g2d, posX, posY, rectWidth, rectHeight, Color.BLUE, name_P1);


    draw_remaining_walls_V3(g2d, 10, posX + (rectWidth + geo.caseSize / 2), posY + (rectHeight / 4), rectWidth,
        rectHeight);

        // V2
        // draw_remaining_walls_V2(g2d, 10, posX + (rectWidth + geo.caseSize / 2),
        // posY + (rectHeight / 4), rectWidth, rectHeight);

    posY = (gameBoard.getHeight() - (geo.caseSize)) - (rectHeight / 4);
    draw_remaining_walls_V3(g2d, 10, posX + (rectWidth + geo.caseSize / 2), posY, rectWidth,
        rectHeight);

    g2d.setStroke(original);

    // V1
    // rectWidth = geo.caseSize * 7;

    // rectHeight = geo.caseSize * 10;
    // posY = (gameBoard.getHeight() / 2) - (rectHeight / 2) - geo.caseSize / 2;
    // posX = geo.caseSize / 2;

    // draw_remaining_walls(g2d, new Color(30, 80, 180, 128),10, posX, posY,
    // rectWidth, rectHeight);

    // posX = (gameBoard.getWidth()) - rectWidth - (geo.caseSize / 2);
    // draw_remaining_walls(g2d, new Color(230, 40, 40, 128), 10, posX, posY,
    // rectWidth, rectHeight);


 

    if (wallPreview != null) {
      // rectWidth = geo.boardSize;
      drawWallPreview(g2d, wallPreview, geo.caseSize * 2);
    }

        draw_player(g2d, 0, 4, Color.RED);

        draw_player(g2d, 8, 4, Color.BLUE);
        
        for (MyButton button : buttons) {
            button.draw_circle(g2d);
        }
    }

    private void draw_player_name(Graphics2D g2d, int posX, int posY, int rectWidth, int rectHeight, Color color, String name){
        BoardGeometry geo = new BoardGeometry(gameBoard.getcaseSize(), gameBoard.getWidth());

        Color originColor = g2d.getColor();
        Font originFont = g2d.getFont();
        // space for name
        g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 128));
        g2d.fillRect(posX, posY, rectWidth, rectHeight);
        g2d.setColor(color);
        g2d.drawRect(posX, posY, rectWidth, rectHeight);
        
        // actually 'draw' the name
        g2d.setFont(new Font("Arial", Font.BOLD, geo.caseSize));
        
        FontMetrics fm = g2d.getFontMetrics();
        
        int x = posX + (rectWidth / 2) - (fm.stringWidth(name) / 2);
        int y = posY + (rectHeight - fm.getHeight()) / 2 + fm.getAscent();
        
        g2d.setColor(Color.WHITE);
        g2d.drawString(name, x, y);

        g2d.setColor(originColor);
        g2d.setFont(originFont);
    }
    
    private void draw_remaining_walls(Graphics2D g2d, Color color, int remaining_walls, int posX, int posY,
            int rectWidth, int rectHeight) {
        int currentCaseSize = gameBoard.getcaseSize();
        int wall_width = rectWidth / 12;
        int wall_height = rectHeight / 5;
        int margin_x = (rectWidth / 4) + (currentCaseSize / 9);
        int margin_y = rectHeight / 25;
        int baseX = posX + (currentCaseSize / 2) + (currentCaseSize / 4);
        int baseY = posY + (currentCaseSize / 2) + (currentCaseSize / 4);
        int offsetX = (margin_x + wall_width) / 2;

    g2d.setColor(color);
    g2d.fillRect(posX, posY, rectWidth, rectHeight);

    Stroke original = g2d.getStroke();
    g2d.setStroke(new BasicStroke(4f));
    g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 255));
    g2d.drawRect(posX, posY, rectWidth, rectHeight);
    g2d.setStroke(original);

    int[] counts = { 3, 2, 3, 2 };
    int[] offsetsX = { 0, offsetX, 0, offsetX };

    int walls_drawn = 0;
    g2d.setColor(Color.YELLOW);
    for (int row = 0; row < counts.length; row++) {
      int rowX = baseX + offsetsX[row];
      int rowY = baseY + row * (wall_height + margin_y);
      for (int col = 0; col < counts[row]; col++) {
        if (walls_drawn >= remaining_walls) {
          break;
        }
        g2d.fillRect(rowX + col * (margin_x + wall_width), rowY, wall_width, wall_height);
        walls_drawn++;
      }
    }

    g2d.setColor(Color.GRAY);
    for (int row = 0; row < counts.length; row++) {
      int rowX = baseX + offsetsX[row];
      int rowY = baseY + row * (wall_height + margin_y);
      for (int col = 0; col < counts[row]; col++) {
        g2d.drawRect(rowX + col * (margin_x + wall_width), rowY, wall_width, wall_height);
      }
    }
  }

  private void draw_remaining_walls_V2(Graphics2D g2d, int remaining_walls, int posX, int posY, int rectWidth,
      int rectHeight) {
    int currentCaseSize = gameBoard.getcaseSize();
    int wallW = currentCaseSize / 3;
    int wallH = currentCaseSize + (currentCaseSize / 4);
    int fontSize = currentCaseSize;

    g2d.setColor(new Color(220, 200, 0, 180)); // yellow
    g2d.fillRect(posX, posY, wallW, wallH);
    g2d.setColor(Color.BLACK);
    g2d.setStroke(new BasicStroke(2f));
    g2d.drawRect(posX, posY, wallW, wallH);

    g2d.setColor(Color.WHITE);
    g2d.setFont(new Font("Arial", Font.BOLD, fontSize));
    FontMetrics fm = g2d.getFontMetrics();
    String text = "x" + remaining_walls;
    int textX = posX + wallW + (currentCaseSize / 4);
    int textY = posY + (wallH / 2) + (fm.getAscent() / 2);
    g2d.drawString(text, textX, textY);

  }

  private void draw_remaining_walls_V3(Graphics2D g2d, int remaining_walls, int posX, int posY, int rectWidth,
      int rectHeight) {
    BoardGeometry geo = new BoardGeometry(gameBoard.getcaseSize(), gameBoard.getWidth());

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
    int textY = posY + (wallH / 2) + (fm.getAscent() / 2);
    g2d.drawString(text, textX, textY);
  }

  private void drawBoard(Graphics2D g2d, int posX, int posY, int rectWidth, int rectHeight) {
    BoardGeometry geo = new BoardGeometry(gameBoard.getcaseSize(), gameBoard.getWidth());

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

  public void drawWallPreview(Graphics2D g2d, WallPreview preview, int cellSize) {
    if (!preview.isVisible())
      return;

    BoardGeometry geo = new BoardGeometry(gameBoard.getcaseSize(), gameBoard.getWidth());

    int line = preview.getLine();
    int col = preview.getCol();

    int px, py, wallWidth, wallHeight;

    if (preview.getOrientation() == WallPreview.Orientation.HORIZONTAL) {
      int wallRow = (line + 1) / 2;
      px = geo.boardX + (((col + 1) * geo.boardSize) + (col * (3 * geo.boardSize))) / 37; // dunno why this formula is better ;-;
      py = geo.boardY + (((wallRow) * geo.boardSize) + (wallRow * (3 * geo.boardSize))) / 37; // instead of getTilePixel()
      wallWidth = (geo.boardSize * 7) / 37;
      wallHeight = geo.margin;

    } else {
      int wallRow = line / 2;
      px = geo.boardX + (((col) * geo.boardSize) + (col * (3 * geo.boardSize))) / 37; // :/
      py = geo.boardY + getTilePixel(wallRow, geo.boardSize);
      wallWidth = geo.margin;
      wallHeight = (geo.boardSize * 7) / 37;
    }

    g2d.setColor(new Color(220, 180, 0, 150)); // yellow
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
    BoardGeometry geo = new BoardGeometry(gameBoard.getcaseSize(), gameBoard.getWidth());

    Color original = g2d.getColor();

    int posX = geo.boardX + getTilePixel(col, geo.boardSize);
    int posY = geo.boardY + getTilePixel(line, geo.boardSize);

    g2d.setColor(color);
    g2d.fillOval(posX, posY, geo.tileSize, geo.tileSize);
    g2d.setColor(original);

    }

    private void draw_player_preview(Graphics2D g2d, int line, int col){
        if (line < 0 || line > 8 || col < 0 || col > 8) {
            return; // invalid position
        }
        BoardGeometry geo = new BoardGeometry(gameBoard.getcaseSize(), gameBoard.getWidth());

        int posX = geo.boardSize + getTilePixel(col, geo.boardSize);
        int posY = geo.boardSize + getTilePixel(line, geo.boardSize);

        Color original = g2d.getColor();
        g2d.setColor(new Color(150, 150, 150, 150));
        g2d.fillOval(posX+(geo.tileSize/4), posY+(geo.tileSize/4), geo.tileSize/2, geo.tileSize/2);
        g2d.setColor(original);
    }

    private int getTilePixel(int index, int boardSize) {
      return ((index + 1) * boardSize) / GRID_DIVISOR + (index * (TILE_RATIO * boardSize)) / GRID_DIVISOR;
    }

  public List<MyButton> getButtons() {
    return buttons;
  }
}
