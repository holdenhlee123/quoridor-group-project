package View;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import Global.State;
import Modele.QuoridorModele;
import Structures.BoardGeometry;

public class GameBoardView {
  private List<MyButton> buttons;
  private QuoridorModele modele;
  private Game gameBoard;
  private BoardGeometry geo;
  private GameBoard_State board;

  int lastCaseSize = -1;
  int lastWidth = -1;
  int lastHeight = -1;

  public GameBoardView(Game game, GameBoard_State gameBoard_state) {
    this.gameBoard = game;
    this.buttons = new ArrayList<>();
    this.board = gameBoard_state;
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
          "Return", geo.caseSize * 3 / 2, () -> {
            gameBoard.setState(State.GAMEOVER);
          }));

    }

  }

  public void updateGeometryIfNeeded() {
    System.out.println("Updated geometry, width =" + gameBoard.getWidth());
    geo = new BoardGeometry(gameBoard.getcaseSize(), gameBoard.getWidth(), gameBoard.getHeight());
  }

  public void DrawViewBoard(Graphics2D g2d) {
    modele = gameBoard.getGameFile().modele;

    updateGeometryIfNeeded();
    updateButtonsIfNeeded();
    g2d.drawImage(Images.background, 0, 0, gameBoard.getWidth(), gameBoard.getHeight(), null);

    int posX, posY, rectWidth, rectHeight;

    board.drawBoard(g2d, geo.boardX, geo.boardY, geo.boardSize, geo.boardSize);

    // draw player's names
    rectWidth = geo.caseSize * 12;
    rectHeight = geo.caseSize * 3;
    posX = (geo.caseSize * 2);
    posY = gameBoard.getHeight() - geo.caseSize * 4;

    String name_P1 = gameBoard.getGameFile().player1Name;
    String name_P2 = gameBoard.getGameFile().player2Name;
    board.draw_player_name(g2d, posX, posY, rectWidth, rectHeight, Color.BLUE, name_P1, false, true);
    posX = posX + (rectWidth / 2 + geo.caseSize + geo.caseSize / 10);
    posY = posY + (rectHeight / 3);

    board.draw_remaining_walls(g2d, modele.getWallNbP1(), posX, posY, rectWidth, rectHeight);

    posX = geo.caseSize * 2;
    posY = geo.caseSize * 2;
    board.draw_player_name(g2d, posX, posY, rectWidth, rectHeight, Color.RED, name_P2, false, false);

    posX = posX + (rectWidth / 2 + geo.caseSize + geo.caseSize / 10);
    posY += (rectHeight / 3);

    board.draw_remaining_walls(g2d, modele.getWallNbP2(), posX, posY, rectWidth,
        rectHeight);

    int playerX = geo.boardX + board.getTilePixel(modele.getColumnP1(), geo.boardSize);
    int playerY = geo.boardY + board.getTilePixel(modele.getLineP1(), geo.boardSize);
    // Glowing knowing who plays !
    if (gameBoard.getGameFile().modele.getActivePlayer() == 2) {
      playerX = geo.boardX + board.getTilePixel(modele.getColumnP2(), geo.boardSize);
      playerY = geo.boardY + board.getTilePixel(modele.getLineP2(), geo.boardSize);
    }
    gameBoard.drawGlow(g2d, playerX + geo.tileSize / 4, playerY + geo.tileSize / 4, geo.tileSize, geo.tileSize, 0.5f);

    board.draw_player(g2d, modele.getLineP1(), modele.getColumnP1(), Color.BLUE, true);

    board.draw_player(g2d, modele.getLineP2(), modele.getColumnP2(), Color.RED, false);

    board.draw_walls(g2d, modele);

    board.draw_last_turn_feedback(g2d, geo);

    for (MyButton button : buttons) {
      if (button.getString().equals("?") || button.getString().equals("≡")) {
        button.draw_circle(g2d);
      } else {
        button.draw(g2d, false);
      }
    }
  }

  public List<MyButton> getButtons() {
    return buttons;
  }

}
