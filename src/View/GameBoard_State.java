package View;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.util.ArrayList;
import java.util.List;

import Controller.PawnMouseController;
import Controller.WallPreview;
import Global.State;
import Modele.QuoridorModele;
import Structures.BoardGeometry;
import Structures.Move;
import Structures.WallPlacement;

public class GameBoard_State {
  private List<MyButton> buttons;
  private Game gameBoard;
  int lastCaseSize = -1;
  int lastWidth = -1;
  int lastHeight = -1;
  private WallPreview wallPreview;
  private QuoridorModele modele;
  private BoardGeometry geo;
  private boolean show_player_preview;

  private Move last_PlayerMove = null;
  private WallPlacement last_WallPlaced = null;
  private boolean show_Feedback = false;

  public GameBoard_State(Game game) {
    this.gameBoard = game;
    this.buttons = new ArrayList<>();
    show_player_preview = true;
  }

  private void updateButtonsIfNeeded() {

    if (geo.caseSize != lastCaseSize || lastWidth != gameBoard.getWidth() || lastHeight != gameBoard.getHeight()) {
      lastCaseSize = geo.caseSize;
      lastWidth = gameBoard.getWidth();
      lastHeight = gameBoard.getHeight();
      buttons.clear(); // delete old button

      buttons.add(new MyButton(gameBoard.getWidth() - (geo.caseSize * 5 / 2),
          (gameBoard.getHeight() - (geo.caseSize * 5 / 2)),
          geo.caseSize * 2,
          geo.caseSize * 2,
          "?", geo.caseSize, () -> gameBoard.setState(State.HELP)));

      buttons.add(new MyButton((gameBoard.getWidth() - (geo.caseSize * 5 / 2)),
          geo.caseSize / 2,
          geo.caseSize * 2,
          geo.caseSize * 2,
          "≡", geo.caseSize, () -> gameBoard.setState(State.GAME_OPTIONS)));

      buttons.add(new MyButton(geo.caseSize * 3,
          gameBoard.getHeight() / 2,
          geo.caseSize * 4 + geo.caseSize,
          geo.caseSize * 2,
          "UNDO",
          geo.caseSize,
          () -> {
            if (modele != null) {
              modele.undo();
              hide_feedback();
              gameBoard.repaint();
            }
          }));

      buttons.add(new MyButton(geo.caseSize * 8 + geo.caseSize / 2,
          gameBoard.getHeight() / 2,
          geo.caseSize * 4 + geo.caseSize / 2,
          geo.caseSize * 2,
          "REDO",
          geo.caseSize,
          () -> {
            if (modele != null) {
              modele.redo();
              hide_feedback();
            }
          }));

      buttons.add(new MyButton(geo.caseSize * 3,
          gameBoard.getHeight() / 2 + geo.caseSize * 3,
          geo.caseSize * 10,
          geo.caseSize * 3,
          "HINT", geo.caseSize * 2, () -> {
            System.out.println("TO the direction of victory!!!! ");
          }));

    }

  }

  public void updateGeometryIfNeeded() {
    geo = new BoardGeometry(gameBoard.getcaseSize(), gameBoard.getWidth(), gameBoard.getHeight());
  }

  private void updatePreviewIfNeeded() {
    wallPreview = gameBoard.wallpreview;
  }

  public void drawGameBoard(Graphics2D g2d) {
    modele = gameBoard.getGameFile().modele;

    if (modele.getWinningPlayer() != 0) {
      gameBoard.setState(State.GAMEOVER);
    }

    updatePreviewIfNeeded();
    updateGeometryIfNeeded();
    updateButtonsIfNeeded();
    g2d.drawImage(Images.background, 0, 0, gameBoard.getWidth(), gameBoard.getHeight(), null);

    int posX, posY, rectWidth, rectHeight;

    drawBoard(g2d, geo.boardX, geo.boardY, geo.boardSize, geo.boardSize);

    // draw player's names
    rectWidth = geo.caseSize * 12;
    rectHeight = geo.caseSize * 3;
    posX = (geo.caseSize * 2);
    posY = gameBoard.getHeight() - geo.caseSize * 4;

    String name_P1 = gameBoard.getGameFile().player1Name;
    String name_P2 = gameBoard.getGameFile().player2Name;
    draw_player_name(g2d, posX, posY, rectWidth, rectHeight, Color.BLUE, name_P1);
    posX = posX + (rectWidth / 2 + geo.caseSize + geo.caseSize / 10);
    posY = posY + (rectHeight / 3);

    draw_remaining_walls(g2d, modele.getWallNbP1(), posX, posY, rectWidth,
        rectHeight);

    posX = geo.caseSize * 2;
    posY = geo.caseSize * 2;
    draw_player_name(g2d, posX, posY, rectWidth, rectHeight, Color.RED, name_P2);

    posX = posX + (rectWidth / 2 + geo.caseSize + geo.caseSize / 10);
    posY += (rectHeight / 3);

    draw_remaining_walls(g2d, modele.getWallNbP2(), posX, posY, rectWidth,
        rectHeight);

    if (wallPreview != null) {
      drawWallPreview(g2d, wallPreview, geo.caseSize * 2);
    }

    int playerX = geo.boardX + getTilePixel(modele.getColumnP1(), geo.boardSize);
    int playerY = geo.boardY + getTilePixel(modele.getLineP1(), geo.boardSize);
    // Glowing knowing who plays !
    if (gameBoard.getGameFile().modele.getActivePlayer() == 2) {
      playerX = geo.boardX + getTilePixel(modele.getColumnP2(), geo.boardSize);
      playerY = geo.boardY + getTilePixel(modele.getLineP2(), geo.boardSize);
    }
    gameBoard.drawGlow(g2d, playerX + geo.tileSize / 4, playerY + geo.tileSize / 4, geo.tileSize, geo.tileSize, 0.5f);

    draw_player(g2d, modele.getLineP1(), modele.getColumnP1(), Color.BLUE);

    draw_player(g2d, modele.getLineP2(), modele.getColumnP2(), Color.RED);

    draw_walls(g2d, modele);

    draw_last_turn_feedback(g2d, geo);

    drawValidMoveHighlights(g2d, geo, show_player_preview);
    drawDraggedPawn(g2d, geo);

    for (MyButton button : buttons) {
      if (button.getString().equals("?") || button.getString().equals("≡")) {
        button.draw_circle(g2d);
      } else {
        button.draw(g2d);
      }
    }
  }

  public void drawBoard(Graphics2D g2d, int posX, int posY, int rectWidth, int rectHeight) {

    g2d.drawImage(Images.BoardWithoutPreview, posX, posY, rectWidth, rectHeight, null);

    g2d.setColor(new Color(242, 186, 82));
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

  public void draw_player_name(Graphics2D g2d, int posX, int posY, int rectWidth, int rectHeight, Color color,
      String name) {
    Color originColor = g2d.getColor();
    Font originFont = g2d.getFont();
    Stroke originalStroke = g2d.getStroke();
    g2d.setStroke(new BasicStroke(5f));
    g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 128));
    g2d.fillRect(posX, posY, rectWidth, rectHeight);
    g2d.setColor(color);
    g2d.drawRect(posX, posY, rectWidth, rectHeight);

    g2d.setFont(new Font("Adwaita Mono", Font.BOLD, rectHeight / 3));
    FontMetrics fm = g2d.getFontMetrics();
    int padding = rectWidth / 20, maxW = rectWidth / 2;

    // build wrapped lines
    List<String> lines = new ArrayList<>();
    for (String word : name.split(" ")) {
      if (lines.isEmpty() || fm.stringWidth(lines.get(lines.size() - 1) + " " + word) > maxW)
        lines.add(word);
      else
        lines.set(lines.size() - 1, lines.get(lines.size() - 1) + " " + word);
    }

    g2d.setColor(Color.WHITE);
    int startY = posY + (rectHeight - fm.getHeight() * lines.size()) / 2 + fm.getAscent();
    for (int i = 0; i < lines.size(); i++)
      g2d.drawString(lines.get(i), posX + padding, startY + i * fm.getHeight());

    g2d.setColor(originColor);
    g2d.setFont(originFont);
    g2d.setStroke(originalStroke);
  }

  private void draw_remaining_walls(Graphics2D g2d, int remaining_walls, int posX, int posY, int rectWidth,
      int rectHeight) {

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

    g2d.setFont(new Font("Adwaita Mono", Font.BOLD, fontSize)); // text
    FontMetrics fm = g2d.getFontMetrics();
    String text = "x" + remaining_walls;
    int textX = posX + 2 * wallW + (geo.caseSize * 2);
    int textY = posY + (wallH / 3) + (fm.getAscent() / 2);
    g2d.drawString(text, textX, textY);

    g2d.setStroke(origin);
  }

  public void drawWallPreview(Graphics2D g2d, WallPreview preview, int cellSize) {
    if (!preview.getVisible()) {
      return;
    }

    int line = preview.getLine();
    int col = preview.getCol();

    int px, py, wallWidth, wallHeight;

    if (preview.getOrientation() == WallPreview.Orientation.HORIZONTAL) {
      int wallRow = (line + 1) / 2;
      px = geo.boardX + (((col + 1) * geo.boardSize) + (col * (3 * geo.boardSize))) / 37; // dunno why this formula is
                                                                                          // better ;-;
      py = geo.boardY + (((wallRow) * geo.boardSize) + (wallRow * (3 * geo.boardSize))) / 37; // instead of
                                                                                              // getTilePixel()
      wallWidth = (geo.boardSize * 7) / 37;
      wallHeight = geo.margin;

    } else {
      int wallRow = line / 2;
      px = geo.boardX + (((col + 1) * geo.boardSize) + ((col + 1) * (3 * geo.boardSize))) / 37; // :/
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

    Color original = g2d.getColor();

    int posX = geo.boardX + getTilePixel(col, geo.boardSize);
    int posY = geo.boardY + getTilePixel(line, geo.boardSize);

    g2d.setColor(color);
    g2d.fillOval(posX, posY, geo.tileSize, geo.tileSize);
    g2d.setColor(original);

  }

  private void draw_walls(Graphics2D g2d, QuoridorModele modele) {
    int[][] grid = modele.getWalls();
    boolean[][] wallSecondPart = new boolean[modele.getDimension() * 2 - 1][modele.getDimension()];

    for (int i = 0; i < modele.getDimension() * 2 - 1; i++) {
      for (int j = 0; j < modele.getDimension(); j++) {
        if (grid[i][j] != 0 && !wallSecondPart[i][j]) {
          draw_oneWall(g2d, i, j, new Color(220, 180, 0), wallSecondPart);
        }
      }
    }
  }

  private void draw_oneWall(Graphics2D g2d, int line, int col, Color color, boolean[][] wallSecondPart) {
    int px, py, wallWidth, wallHeight;

    if (line % 2 != 0) {
      wallSecondPart[line][col + 1] = true;
      int wallRow = (line + 1) / 2;
      px = geo.boardX + (((col + 1) * geo.boardSize) + (col * (3 * geo.boardSize))) / 37; // dunno why this formula is
      // better ;-;
      py = geo.boardY + ((wallRow * geo.boardSize) + (wallRow * (3 * geo.boardSize))) / 37; // instead of
                                                                                            // getTilePixel()
      wallWidth = ((geo.boardSize * 7) / 37);
      wallHeight = geo.margin;

    } else {
      int wallRow = line / 2;

      wallSecondPart[line + 2][col] = true;
      px = geo.boardX + (((col + 1) * geo.boardSize) + ((col + 1) * (3 * geo.boardSize))) / 37; // :/
      py = geo.boardY + getTilePixel(wallRow, geo.boardSize);
      wallWidth = geo.margin;
      wallHeight = (geo.boardSize * 7) / 37;
    }

    //g2d.setColor(color);
    //g2d.fillRect(px, py, wallWidth, wallHeight);
    g2d.drawImage(Images.Wall, px, py, wallWidth, wallHeight, null);
  }

  private int getTilePixel(int index, int boardSize) {
    return (((index + 1) * boardSize) + (index * (geo.TILE_RATIO * boardSize))) / geo.GRID_DIVISOR;
  }

  private void draw_player_preview(Graphics2D g2d, Move mov) {
    int line = mov.getLine();
    int col = mov.getColumn();
    if (line < 0 || line > 8 || col < 0 || col > 8) {
      return; // invalid position
    }

    int posX = geo.boardX + getTilePixel(col, geo.boardSize);
    int posY = geo.boardY + getTilePixel(line, geo.boardSize);

    Color original = g2d.getColor();
    g2d.setColor(new Color(200, 200, 200, 150));
    g2d.fillOval(posX + (geo.tileSize / 4), posY + (geo.tileSize / 4), geo.tileSize / 2, geo.tileSize / 2);
    g2d.setColor(original);
  }

  public List<MyButton> getButtons() {
    return buttons;
  }

  public void set_modele(QuoridorModele modele) {
    this.modele = modele;
  }

  private void drawDraggedPawn(Graphics2D g2d, BoardGeometry geo) {
    PawnMouseController pc = gameBoard.getPawnController();
    if (pc == null || !pc.isDragging())
      return;

    int activePlayer = modele.getActivePlayer();
    Color pawnColor = (activePlayer == 1) ? Color.BLUE : Color.RED;

    // Draw pawn following the mouse
    int size = geo.tileSize;
    g2d.setColor(pawnColor);
    g2d.fillOval(pc.getDragPixelX() - size / 2,
        pc.getDragPixelY() - size / 2,
        size, size);

  }

  private void drawValidMoveHighlights(Graphics2D g2d, BoardGeometry geo, boolean show_preview) {
    PawnMouseController pc = gameBoard.getPawnController();
    if (pc == null || !pc.isDragging() || modele == null)
      return;

    Color originalPlayer = (modele.getActivePlayer() == 1) ? new Color(153, 153, 255) : new Color(255, 153, 153);
    draw_player(g2d, pc.getPawnLine(), pc.getPawnCol(), originalPlayer);

    if (show_preview) {
      int dim = modele.getDimension();
      for (int line = 0; line < dim; line++) {
        for (int col = 0; col < dim; col++) {
          if (modele.validMove(line, col)) {
            draw_player_preview(g2d, new Move(line, col));
          }
        }
      }
    }

    // Highlight the cell currently hovered
    g2d.setColor(new Color(200, 200, 200));
    g2d.fillRect(geo.boardX + getTilePixel(pc.getHoveredCol(), geo.boardSize),
        geo.boardY + getTilePixel(pc.getHoveredLine(), geo.boardSize),
        geo.tileSize, geo.tileSize);
  }

  public boolean get_ShowPlayerPreview() {
    return show_player_preview;
  }

  public void set_ShowPlayerPreview(boolean b) {
    this.show_player_preview = b;
  }

  public void set_lastPlayerMove(Move previousPosition) {
    this.last_PlayerMove = previousPosition;
    this.last_WallPlaced = null;
    this.show_Feedback = true;
  }

  public void set_lastWallPlaced(WallPlacement wall) {
    this.last_WallPlaced = wall;
    this.last_PlayerMove = null;
    this.show_Feedback = true;
  }

  public void hide_feedback() {
    this.show_Feedback = false;
  }

  private void draw_last_turn_feedback(Graphics2D g2d, BoardGeometry geo) {
    if (!show_Feedback)
      return;

    if (last_PlayerMove != null) {
      QuoridorModele modele = gameBoard.getGameFile().modele;
      int justMoved = (modele.getActivePlayer() == 1) ? 2 : 1;

      int currentLine = (justMoved == 1) ? modele.getLineP1() : modele.getLineP2();
      int currentCol = (justMoved == 1) ? modele.getColumnP1() : modele.getColumnP2();

      int x1 = geo.boardX + getTilePixel(last_PlayerMove.getColumn(), geo.boardSize) + geo.tileSize / 2;
      int y1 = geo.boardY + getTilePixel(last_PlayerMove.getLine(), geo.boardSize) + geo.tileSize / 2;

      int x2 = geo.boardX + getTilePixel(currentCol, geo.boardSize) + geo.tileSize / 2;
      int y2 = geo.boardY + getTilePixel(currentLine, geo.boardSize) + geo.tileSize / 2;

      Stroke original = g2d.getStroke();
      g2d.setStroke(new BasicStroke(geo.tileSize / 5f));
      g2d.setColor(new Color(0, 255, 0, 75));
      g2d.drawLine(x1, y1, x2, y2);

      int dotSize = geo.tileSize / 3;
      g2d.fillOval(x1 - dotSize / 2, y1 - dotSize / 2, dotSize, dotSize);
      g2d.setStroke(original);

    } else if (last_WallPlaced != null) {
      int line = last_WallPlaced.getLine();
      int col = last_WallPlaced.getColumn();

      int px, py, wallWidth, wallHeight;

      if (line % 2 == 1) { // horizontal
        int wallRow = (line - 1) / 2;
        px = geo.boardX + (((col + 1) * geo.boardSize) + (col * (geo.TILE_RATIO * geo.boardSize))) / geo.GRID_DIVISOR;
        py = geo.boardY + ((wallRow + 1) * geo.boardSize) / geo.GRID_DIVISOR
            + ((wallRow + 1) * (geo.TILE_RATIO * geo.boardSize)) / geo.GRID_DIVISOR;
        wallWidth = 2 * geo.tileSize + geo.margin;
        wallHeight = geo.margin;
      } else { // vertical
        int wallRow = line / 2;
        px = geo.boardX
            + (((col + 1) * geo.boardSize) + ((col + 1) * (geo.TILE_RATIO * geo.boardSize))) / geo.GRID_DIVISOR;
        py = geo.boardY + getTilePixel(wallRow, geo.boardSize);
        wallWidth = geo.margin;
        wallHeight = 2 * geo.tileSize + geo.margin;
      }

      g2d.setColor(new Color(170, 255, 170));
      g2d.fillRect(px, py, wallWidth, wallHeight);

      Stroke original = g2d.getStroke();
      g2d.setColor(new Color(0, 255, 0, 100));
      g2d.setStroke(new BasicStroke(2f));
      g2d.drawRect(px, py, wallWidth, wallHeight);
      g2d.setStroke(original);
    }
  }
}
