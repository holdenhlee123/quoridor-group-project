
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

public class TutorialState {
  private Game gameBoard;
  protected BoardGeometry geo;
  GameBoard_State dummyGameBoard;

  public TutorialState(Game game) {
    this.gameBoard = game;
    dummyGameBoard = new GameBoard_State(game);
  }

  private enum Stage {
    MOVE,
    WALL,
    DESTINATION,
    JUMP,
    JUMP2
  }

  private Stage currStage = Stage.MOVE;

  private void drawHighlight(Graphics2D g2, int x, int y, int width, int height) {
    g2.setColor(new Color(0, 0, 0, 150)); // semi-transparent black
    g2.fillRect(0, 0, gameBoard.getWidth(), y);
    g2.fillRect(0, y, x, height);
    g2.fillRect(x + width, y, gameBoard.getWidth(), height);
    g2.fillRect(0, y + height, gameBoard.getWidth(), gameBoard.getHeight());

  }

  public void drawGameBoard(Graphics2D g2d) {
    dummyGameBoard.drawGameBoard(g2d);

    switch (currStage) {
      case MOVE:
        drawHighlight(g2d, 100, 100, 200, 200);

      default:
        break;
    }
  }

  public List<MyButton> getButtons() {
    return dummyGameBoard.getButtons();
  }

}
