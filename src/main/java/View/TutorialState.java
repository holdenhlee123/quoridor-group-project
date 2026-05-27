
package View;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import Global.OurConfiguration;
import Global.State;
import Modele.QuoridorModele;
import Structures.BoardGeometry;
import Structures.Move;
import Structures.WallPlacement;

public class TutorialState {
  private Game gameBoard;
  List<MyButton> buttons;
  protected BoardGeometry geo;
  GameBoard_State dummyGameBoard;
  private int lastStage;

  public TutorialState(Game game, GameBoard_State gb) {
    this.gameBoard = game;
    dummyGameBoard = gb;
    game.getGameFile().modele.setWhoseTurn(1);
    currStage = 1;
    lastStage = 1;
    buttons = new ArrayList<>();
  }

  public void updateGeometryIfNeeded() {
    geo = new BoardGeometry(gameBoard.getcaseSize(), gameBoard.getWidth(), gameBoard.getHeight());
  }

  private static int currStage = 1;

  public static boolean moveStage() {
    return currStage == 1;
  }

  public static boolean wallStage() {
    return currStage == 2;
  }

  public static boolean jumpStage() {
    return currStage == 3;
  }

  public static boolean jumpStageAfter() {
    return currStage == 4;
  }

  public static void nextStage() {
    currStage++;
  }

  private void drawHighlight(Graphics2D g2, int x, int y, int width, int height) {
    g2.setColor(new Color(0, 0, 0, 150)); // semi-transparent black
    g2.fillRect(0, 0, gameBoard.getWidth(), y);
    g2.fillRect(0, y, x, height);
    g2.fillRect(x + width, y, gameBoard.getWidth(), height);
    g2.fillRect(0, y + height, gameBoard.getWidth(), gameBoard.getHeight());

  }

  public void drawGameBoard(Graphics2D g2d) {
    updateGeometryIfNeeded();
    dummyGameBoard.drawGameBoard(g2d);
    g2d.setFont(new Font("Times New Roman", Font.BOLD, geo.margin));
    dummyGameBoard.hide_feedback();
    gameBoard.getGameFile().modele.clear_lastTurn();

    switch (currStage) {
      case 1:
        drawHighlight(g2d, geo.boardX + dummyGameBoard.getTilePixel(3, geo.boardSize) - geo.margin,
            geo.boardY + dummyGameBoard.getTilePixel(7, geo.boardSize) - geo.margin, geo.margin * 13, geo.margin * 9);
        g2d.setColor(OurConfiguration.FontColor());
        g2d.drawString("Drag the pawn to move. Once used to the rules,",
            geo.boardX + dummyGameBoard.getTilePixel(2, geo.boardSize) - geo.margin,
            geo.boardY + dummyGameBoard.getTilePixel(7, geo.boardSize) - geo.margin * 3);
        g2d.drawString("you can quickly move by clicking on the destination case",
            geo.boardX + dummyGameBoard.getTilePixel(2, geo.boardSize) - geo.margin,
            geo.boardY + dummyGameBoard.getTilePixel(7, geo.boardSize) - geo.margin * 1);

        break;
      case 2:
        if (lastStage == 1) {
          lastStage++;
          gameBoard.getGameFile().modele.playTurn(new Move(1, 4));
        }

        drawHighlight(g2d, geo.boardX + dummyGameBoard.getTilePixel(4, geo.boardSize) - geo.margin * 1,
            geo.boardY + dummyGameBoard.getTilePixel(1, geo.boardSize) + geo.margin * 2, geo.margin * 9,
            geo.margin * 3);
        g2d.setColor(OurConfiguration.FontColor());
        g2d.drawString("Click on the gap to place a wall",
            geo.boardX + dummyGameBoard.getTilePixel(3, geo.boardSize) - geo.margin,
            geo.boardY + dummyGameBoard.getTilePixel(2, geo.boardSize) + geo.margin * 3);
        g2d.drawString("You must always leave a path for your opponent!",
            geo.boardX + dummyGameBoard.getTilePixel(3, geo.boardSize) - geo.margin,
            geo.boardY + dummyGameBoard.getTilePixel(2, geo.boardSize) + geo.margin * 5);
        break;

      case 3:
        if (lastStage == 2) {
          lastStage++;
          gameBoard.getGameFile().modele.playTurn(new Move(4, 4));
          gameBoard.getGameFile().modele.playTurn(new Move(5, 4));
          gameBoard.getGameFile().modele.setWhoseTurn(1);
          dummyGameBoard.hide_feedback();
        }
        g2d.setColor(new Color(0, 255, 0, 150));
        g2d.fillRect(geo.boardX + dummyGameBoard.getTilePixel(4, geo.boardSize),
            geo.boardY + dummyGameBoard.getTilePixel(3, geo.boardSize), geo.tileSize, geo.tileSize);
        drawHighlight(g2d, geo.boardX + dummyGameBoard.getTilePixel(4, geo.boardSize) - geo.margin,
            geo.boardY + dummyGameBoard.getTilePixel(3, geo.boardSize) - geo.margin, geo.margin * 5, geo.margin * 13);
        g2d.setColor(OurConfiguration.FontColor());
        g2d.drawString("When face-to-face, you can jump over your opponent",
            geo.boardX + dummyGameBoard.getTilePixel(3, geo.boardSize) - geo.margin,
            geo.boardY + dummyGameBoard.getTilePixel(2, geo.boardSize) + geo.margin * 3);
        break;

      case 4:
        if (lastStage == 3) {
          lastStage++;
          gameBoard.getGameFile().modele.playTurn(new Move(2, 4));
        }
        g2d.setColor(new Color(0, 255, 0, 150));
        g2d.fillRect(geo.boardX + dummyGameBoard.getTilePixel(5, geo.boardSize),
            geo.boardY + dummyGameBoard.getTilePixel(2, geo.boardSize), geo.tileSize, geo.tileSize);
        drawHighlight(g2d, geo.boardX + dummyGameBoard.getTilePixel(4, geo.boardSize) - geo.margin,
            geo.boardY + dummyGameBoard.getTilePixel(2, geo.boardSize) - geo.margin, geo.margin * 9, geo.margin * 13);
        g2d.setColor(OurConfiguration.FontColor());
        g2d.drawString("If the forward jump is blocked, you can jump diagonally",
            geo.boardX + dummyGameBoard.getTilePixel(2, geo.boardSize) - geo.margin,
            geo.boardY + dummyGameBoard.getTilePixel(4, geo.boardSize) + geo.margin * 3);
        break;
      case 5:
        if (lastStage == 4) {
          lastStage++;
          gameBoard.getGameFile().modele.undo();
          gameBoard.getGameFile().modele.playTurn(new WallPlacement(2, 3));
          buttons.add(new MyButton(0, 0, gameBoard.getWidth(), gameBoard.getHeight(), "", 0, () -> {
            buttons.clear();
            buttons.add(new MyButton(0, 0, gameBoard.getWidth(), gameBoard.getHeight(), "", 0, () -> {
              buttons.clear();
              nextStage();
            }));
          }));
          gameBoard.getGameFile().modele.setWhoseTurn(1);
        }
        drawHighlight(g2d, geo.boardX + dummyGameBoard.getTilePixel(3, geo.boardSize) - geo.margin,
            geo.boardY + dummyGameBoard.getTilePixel(2, geo.boardSize) - geo.margin, geo.margin * 9, geo.margin * 13);
        g2d.setColor(new Color(255, 0, 0, 150));
        g2d.fillRect(geo.boardX + dummyGameBoard.getTilePixel(3, geo.boardSize),
            geo.boardY + dummyGameBoard.getTilePixel(2, geo.boardSize), geo.tileSize, geo.tileSize);
        g2d.setColor(OurConfiguration.FontColor());
        g2d.drawString("Be careful as the diagonal jump can be blocked",
            geo.boardX + dummyGameBoard.getTilePixel(2, geo.boardSize) - geo.margin,
            geo.boardY + dummyGameBoard.getTilePixel(1, geo.boardSize) + geo.margin * 1);
        g2d.drawString("As seen here in red", geo.boardX + dummyGameBoard.getTilePixel(2, geo.boardSize) - geo.margin,
            geo.boardY + dummyGameBoard.getTilePixel(3, geo.boardSize) + geo.margin * 1);
        break;
      case 6:
        if (lastStage == 5) {
          gameBoard.getGameFile().modele = new QuoridorModele();
          buttons.add(new MyButton(0, 0, gameBoard.getWidth(), gameBoard.getHeight(), "", 0, () -> {
            buttons.clear();
            gameBoard.setState(State.PLAYER_SELECTION);
          }));
        }
        drawHighlight(g2d, geo.boardX + dummyGameBoard.getTilePixel(0, geo.boardSize) - geo.margin,
            geo.boardY + dummyGameBoard.getTilePixel(0, geo.boardSize) - geo.margin, geo.boardSize, geo.margin * 5);
        g2d.setColor(OurConfiguration.FontColor());
        g2d.drawString("Reach the other end of the board first to win!",
            geo.boardX + dummyGameBoard.getTilePixel(2, geo.boardSize) - geo.margin,
            geo.boardY + dummyGameBoard.getTilePixel(1, geo.boardSize) + geo.margin * 3);

      default:
        break;
    }
  }

  public List<MyButton> getButtons() {
    return buttons;
  }

}
