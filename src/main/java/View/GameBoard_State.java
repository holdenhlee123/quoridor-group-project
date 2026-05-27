package View;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.util.ArrayList;
import java.util.List;

import Controller.PawnMouseController;
import Controller.WallPreview;
import Global.OurConfiguration;
import Global.State;
import Modele.QuoridorModele;
import Structures.BoardGeometry;
import Structures.Move;
import Structures.Turn;

public class GameBoard_State {
  private List<MyButton> buttons;
  private Game gameBoard;
  int lastCaseSize = -1;
  int lastWidth = -1;
  int lastHeight = -1;
  private WallPreview wallPreview;
  private QuoridorModele modele;
  protected BoardGeometry geo;
  private boolean click_player_preview;
  private boolean show_player_preview;
  private boolean show_Feedback = false;
  private boolean differentiatePlayersWalls = false;
  private boolean destinationHighlight = true;
  private Color lastFontColor = Color.WHITE;

  public GameBoard_State(Game game) {
    this.gameBoard = game;
    this.buttons = new ArrayList<>();
    show_player_preview = true;
  }

  private void updateButtonsIfNeeded() {

    if (geo.caseSize != lastCaseSize || lastWidth != gameBoard.getWidth() || lastHeight != gameBoard.getHeight() || lastFontColor != OurConfiguration.FontColor()) {
      lastCaseSize = geo.caseSize;
      lastWidth = gameBoard.getWidth();
      lastHeight = gameBoard.getHeight();
      lastFontColor = OurConfiguration.FontColor();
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
              modele.clear_lastTurn();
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
              modele.clear_lastTurn();
            }
          }));

      buttons.add(new MyButton(geo.caseSize * 3,
          gameBoard.getHeight() / 2 + geo.caseSize * 3,
          geo.caseSize * 10,
          geo.caseSize * 3,
          "HINT", geo.caseSize * 3 / 2, () -> {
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
    draw_player_name(g2d, posX, posY, rectWidth, rectHeight, Color.BLUE, name_P1, modele.getActivePlayer() == 1, true);
    posX = posX + (rectWidth / 2 + geo.caseSize * 9 / 10);
    posY = posY + (rectHeight / 3);

    draw_remaining_walls(g2d, modele.getWallNbP1(), posX, posY, rectWidth,
        rectHeight);

    posX = geo.caseSize * 2;
    posY = geo.caseSize * 2;
    draw_player_name(g2d, posX, posY, rectWidth, rectHeight, Color.RED, name_P2, modele.getActivePlayer() == 2, false);

    posX = posX + (rectWidth / 2 + geo.caseSize * 9 / 10);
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

    draw_walls(g2d, modele);
    draw_last_turn_feedback(g2d, geo);
    draw_player(g2d, modele.getLineP1(), modele.getColumnP1(), Color.BLUE, true);

    draw_player(g2d, modele.getLineP2(), modele.getColumnP2(), Color.RED, false);

    drawValidMoveHighlights(g2d, geo, show_player_preview);
    drawDraggedPawn(g2d, geo);

    if(click_player_preview && show_player_preview){
      for(Move m : modele.getValidMoves()){
        draw_player_preview(g2d, m);
      }
    }


    g2d.setColor(OurConfiguration.FontColor());
    for (MyButton button : buttons) {
      if (button.getString().equals("?") || button.getString().equals("≡")) {
        button.draw_circle(g2d);
      } else {
        button.draw(g2d, false);
      }
    }
  }

  public void drawBoard(Graphics2D g2d, int posX, int posY, int rectWidth, int rectHeight) {
    int borderWidth = rectWidth * 6 / 1000;
    g2d.drawImage(Images.BoardWithoutPreview, posX - borderWidth, posY - borderWidth, rectWidth + 2 * borderWidth,
        rectHeight + 2 * borderWidth, null);

    g2d.setColor(new Color(242, 186, 82));
    Stroke original = g2d.getStroke();
    // g2d.setStroke(new BasicStroke((geo.caseSize / 4)));
    // g2d.drawRect(posX, posY, rectWidth, rectHeight);

    g2d.setStroke(original);

    Color origin = g2d.getColor();
    if (destinationHighlight && modele != null){
      if (modele.getActivePlayer() == 1) {
        g2d.setColor(new Color(0, 0, 255, 80));
        for (int column = 0; column < 9; column++) {
          g2d.fillRect((posX + getTilePixel(column, geo.boardSize)),
              (posY + getTilePixel(0, geo.boardSize)),
              geo.tileSize, geo.tileSize);
        }
      } else if (modele.getActivePlayer() == 2) {
        g2d.setColor(new Color(255, 0, 0, 80));
        for (int column = 0; column < 9; column++) {
          g2d.fillRect((posX + getTilePixel(column, geo.boardSize)),
              (posY + getTilePixel(8, geo.boardSize)),
              geo.tileSize, geo.tileSize);
        }
      }
  }

    g2d.setColor(origin);
  }

  public void draw_player_name(Graphics2D g2d, int posX, int posY, int rectWidth, int rectHeight, Color color,
      String name, boolean isActivePLayer, boolean isPlayer1) {

    Color originColor = g2d.getColor();
    Font originFont = g2d.getFont();
    Stroke originalStroke = g2d.getStroke();
    if (isActivePLayer && Images.PlayerNameBoardActive != null) {
      g2d.drawImage(Images.PlayerNameBoardActive, posX, posY, rectWidth, rectHeight, null);
    }
    if (isPlayer1 && Images.PlayerNameBoard != null) {
      g2d.drawImage(Images.PlayerNameBoard, posX, posY, rectWidth, rectHeight, null);
    } else if (!isPlayer1) {
      if (Images.PlayerNameBoardOpp != null) {
        g2d.drawImage(Images.PlayerNameBoardOpp, posX, posY, rectWidth, rectHeight, null);
      } else if (Images.PlayerNameBoard != null) {
        g2d.drawImage(Images.PlayerNameBoard, posX, posY, rectWidth, rectHeight, null);
      }
    } else {
      g2d.setStroke(new BasicStroke(5f));
      g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 128));
      g2d.fillRect(posX, posY, rectWidth, rectHeight);
      g2d.setColor(color);
      g2d.drawRect(posX, posY, rectWidth, rectHeight);
    }

    g2d.setFont(new Font("Adwaita Mono", Font.BOLD, rectHeight / 3));
    FontMetrics fm = g2d.getFontMetrics();
    int padding = rectWidth / 8, maxW = rectWidth / 2;

    List<String> lines = new ArrayList<>();
    for (String word : name.split(" ")) {
      if (lines.isEmpty() || fm.stringWidth(lines.get(lines.size() - 1) + " " + word) > maxW)
        lines.add(word);
      else
        lines.set(lines.size() - 1, lines.get(lines.size() - 1) + " " + word);
    }

    g2d.setColor(OurConfiguration.FontColor());
    int startY = posY + (rectHeight - fm.getHeight() * lines.size()) / 2 + fm.getAscent();
    for (int i = 0; i < lines.size(); i++)
      g2d.drawString(lines.get(i), posX + padding, startY + i * (fm.getHeight() * 2 / 3));

    g2d.setColor(originColor);
    g2d.setFont(originFont);
    g2d.setStroke(originalStroke);
  }

  public void draw_remaining_walls(Graphics2D g2d, int remaining_walls, int posX, int posY, int rectWidth,
      int rectHeight) {

    Stroke origin = g2d.getStroke();

    int wallW = geo.caseSize / 3;
    int wallH = geo.caseSize + (geo.caseSize / 4);
    int fontSize = geo.caseSize * 2 / 3;

    g2d.setColor(new Color(220, 200, 0, 180)); // yellow
    g2d.fillRect(posX, posY, wallW, wallH); // first wall

    g2d.fillRect(posX + (geo.caseSize), posY + (geo.caseSize / 2), wallH, wallW); // second wall

    g2d.setColor(Color.YELLOW);
    g2d.setStroke(new BasicStroke(2f));
    g2d.drawRect(posX, posY, wallW, wallH);

    g2d.drawRect(posX + (geo.caseSize), posY + (geo.caseSize / 2), wallH, wallW);

    g2d.setColor(OurConfiguration.FontColor()); //
    g2d.drawLine(posX + wallW + (geo.caseSize / 10), posY + wallH + (geo.caseSize / 10), // line between walls
        posX + (geo.caseSize), posY - geo.caseSize / 10); //

    g2d.setFont(new Font("Adwaita Mono", Font.BOLD, fontSize)); // text
    FontMetrics fm = g2d.getFontMetrics();
    String text = "x" + remaining_walls;
    int textX = posX + 2 * wallW + (geo.caseSize) * 5 / 3;
    int textY = posY + (wallH / 3) + (fm.getAscent() * 2 / 3);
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
    Color color;
    if (wallPreview.get_PreviewCanPlace()) {
      color = new Color(255, 255, 0, 128); // YELLOW
    } else {
      color = new Color(255, 0, 0, 128); // RED
    }
    g2d.setColor(color);

    g2d.fillRect(px, py, wallWidth, wallHeight);

    Stroke original = g2d.getStroke();
    g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 230));
    g2d.setStroke(new BasicStroke(2f));
    g2d.drawRect(px, py, wallWidth, wallHeight);
    g2d.setStroke(original);
  }

  public void draw_player(Graphics2D g2d, int line, int col, Color color, boolean isPlayer1) {
    if (line < 0 || line > 8 || col < 0 || col > 8) {
      return; // invalid position
    }
    int posX = geo.boardX + getTilePixel(col, geo.boardSize);
    int posY = geo.boardY + getTilePixel(line, geo.boardSize);
    if (isPlayer1 && Images.BluePawn != null) {
      g2d.drawImage(Images.BluePawn, posX, posY, geo.tileSize, geo.tileSize, null);
      return;
    } else if (!isPlayer1 && Images.RedPawn != null) {
      g2d.drawImage(Images.RedPawn, posX, posY, geo.tileSize, geo.tileSize, null);
      return;
    }

    Color original = g2d.getColor();

    g2d.setColor(color);
    g2d.fillOval(posX, posY, geo.tileSize, geo.tileSize);
    g2d.setColor(original);

  }

  public void draw_walls(Graphics2D g2d, QuoridorModele modele) {
    int[][] grid = modele.getWalls();
    boolean[][] wallSecondPart = new boolean[modele.getDimension() * 2 - 1][modele.getDimension()];

    for (int i = 0; i < modele.getDimension() * 2 - 1; i++) {
      for (int j = 0; j < modele.getDimension(); j++) {
        if (grid[i][j] != 0 && !wallSecondPart[i][j]) {
          draw_oneWall(g2d, i, j, new Color(220, 180, 0), wallSecondPart,true);
          if (differentiatePlayersWalls){
            Composite original = g2d.getComposite();
            g2d.setComposite(AlphaComposite.SrcAtop);
            if (grid[i][j] == 1){
              draw_oneWall(g2d, i, j, new Color(0,0,255,155), wallSecondPart,false);
            }
            else if (grid[i][j] == 2){
              draw_oneWall(g2d, i, j, new Color(255,0,0,155), wallSecondPart,false);
            }
            g2d.setComposite(original);
          }
        }
      }
    }
  }

  private void draw_oneWall(Graphics2D g2d, int line, int col, Color color, boolean[][] wallSecondPart, boolean useImage) {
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
      if (useImage && Images.WallVertical != null) {
        g2d.drawImage(Images.WallVertical, px, py, wallWidth, wallHeight, null);
        return;
      }
    }
    if (useImage && Images.Wall != null) {
      g2d.drawImage(Images.Wall, px, py, wallWidth, wallHeight, null);
      return;
    }
    g2d.setColor(color);
    g2d.fillRect(px, py, wallWidth, wallHeight);

  }

  public int getTilePixel(int index, int boardSize) {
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
    if (activePlayer == 1 && Images.BluePawn != null) {
      g2d.drawImage(Images.BluePawn, pc.getDragPixelX() - size / 2, pc.getDragPixelY() - size / 2, size, size, null);
    } else if (activePlayer == 2 && Images.RedPawn != null) {
      g2d.drawImage(Images.RedPawn, pc.getDragPixelX() - size / 2, pc.getDragPixelY() - size / 2, size, size, null);
    } else {
      g2d.setColor(pawnColor);
      g2d.fillOval(pc.getDragPixelX() - size / 2,
          pc.getDragPixelY() - size / 2,
          size, size);
    }
  }

  private void drawValidMoveHighlights(Graphics2D g2d, BoardGeometry geo, boolean show_preview) {
    PawnMouseController pc = gameBoard.getPawnController();
    if (pc == null || !pc.isDragging() || modele == null)
      return;

    Color originalPlayer = (modele.getActivePlayer() == 1) ? new Color(153, 153, 255) : new Color(255, 153, 153);
    draw_player(g2d, pc.getPawnLine(), pc.getPawnCol(), originalPlayer, modele.getActivePlayer() == 1);

    if (show_preview) {
      for (Move m : modele.getValidMoves())
        draw_player_preview(g2d, m);
    }

    // Highlight the cell currently hovered
    g2d.setColor(new Color(200, 200, 200));
    g2d.fillRect(geo.boardX + getTilePixel(pc.getHoveredCol(), geo.boardSize),
        geo.boardY + getTilePixel(pc.getHoveredLine(), geo.boardSize),
        geo.tileSize, geo.tileSize);
  }

  public boolean get_ClickPlayerPreview(){
    return click_player_preview;
  }

  public void set_ClickPlayerPreview(boolean b) {
    this.click_player_preview = b;
  }

  public boolean get_ShowPlayerPreview() {
    return show_player_preview;
  }

  public boolean getDestinationHighlight() {
    return destinationHighlight;
  }

  public void set_ShowPlayerPreview(boolean b) {
    this.show_player_preview = b;
  }

  public void hide_feedback() {
    this.show_Feedback = false;
  }

  public boolean getDifferentiateWalls(){
    return differentiatePlayersWalls;
  }

  public void setDifferentiateWalls(boolean differentiateWalls){
    differentiatePlayersWalls = differentiateWalls;
  }

  public void setDestinationHighlight(boolean highlight){
    destinationHighlight = highlight;
  }

  public void draw_last_turn_feedback(Graphics2D g2d, BoardGeometry geo) {
    if (!show_Feedback || modele.get_lastTurn() == null)
      return;

    Turn lastTurn = modele.get_lastTurn();
    if (lastTurn.isMove()) {
      QuoridorModele modele = gameBoard.getGameFile().modele;
      int preview_onPlayer = (modele.getActivePlayer() == 1 ? 2 : 1);

      int currentLine = (preview_onPlayer == 1) ? modele.getLineP1() : modele.getLineP2();
      int currentCol = (preview_onPlayer == 1) ? modele.getColumnP1() : modele.getColumnP2();

      int x1 = geo.boardX + getTilePixel(lastTurn.getColumn(), geo.boardSize) + geo.tileSize / 2;
      int y1 = geo.boardY + getTilePixel(lastTurn.getLine(), geo.boardSize) + geo.tileSize / 2;

      int x2 = geo.boardX + getTilePixel(currentCol, geo.boardSize) + geo.tileSize / 2;
      int y2 = geo.boardY + getTilePixel(currentLine, geo.boardSize) + geo.tileSize / 2;

      Stroke original = g2d.getStroke();
      g2d.setStroke(new BasicStroke(geo.tileSize / 5f));
      g2d.setColor(new Color(0, 255, 0, 75));
      g2d.drawLine(x1, y1, x2, y2);

      int dotSize = geo.tileSize / 3;
      g2d.fillOval(x1 - dotSize / 2, y1 - dotSize / 2, dotSize, dotSize);
      g2d.setStroke(original);

    } else {
      int line = lastTurn.getLine();
      int col = lastTurn.getColumn();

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

  private void draw_hint(Graphics2D g2d, Turn turn){
    if (turn.isMove()) {
      QuoridorModele modele = gameBoard.getGameFile().modele;
      int preview_onPlayer = (modele.getActivePlayer() == 1 ? 2 : 1);

      int currentLine = (preview_onPlayer == 1) ? modele.getLineP1() : modele.getLineP2();
      int currentCol = (preview_onPlayer == 1) ? modele.getColumnP1() : modele.getColumnP2();

      int x1 = geo.boardX + getTilePixel(turn.getColumn(), geo.boardSize) + geo.tileSize / 2;
      int y1 = geo.boardY + getTilePixel(turn.getLine(), geo.boardSize) + geo.tileSize / 2;

      int x2 = geo.boardX + getTilePixel(currentCol, geo.boardSize) + geo.tileSize / 2;
      int y2 = geo.boardY + getTilePixel(currentLine, geo.boardSize) + geo.tileSize / 2;

      Stroke original = g2d.getStroke();
      g2d.setStroke(new BasicStroke(geo.tileSize / 5f));
      g2d.setColor(new Color(255, 200, 255, 75));
      g2d.drawLine(x1, y1, x2, y2);

      int dotSize = geo.tileSize / 3;
      g2d.fillOval(x2 - dotSize, y2 - dotSize, dotSize, dotSize);
      g2d.setStroke(original);

    } else {
      int line = turn.getLine();
      int col = turn.getColumn();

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

      g2d.setColor(new Color(255, 200, 255));
      g2d.fillRect(px, py, wallWidth, wallHeight);

      Stroke original = g2d.getStroke();
      g2d.setColor(new Color(255, 200, 255, 100));
      g2d.setStroke(new BasicStroke(2f));
      g2d.drawRect(px, py, wallWidth, wallHeight);
      g2d.setStroke(original);
    }
  }
}
