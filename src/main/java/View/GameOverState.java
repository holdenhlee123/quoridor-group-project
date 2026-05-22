package View;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import Global.OurConfiguration;
import Global.State;

public class GameOverState {
  private final List<MyButton> buttons;
  private final Game boardGame;
  private int lastCaseSize = -1;
  private int lastWidth = -1;
  private int lastHeight = -1;
  private GameBoardView gameBoard;
  private boolean firstTime = true;
  private String player;
  private Color colorWinner;

  public GameOverState(Game game) {
    this.boardGame = game;
    this.buttons = new ArrayList<>();
  }

  public void setGameBoard(GameBoardView gameBoardView){
    this.gameBoard = gameBoardView;
  }

  private void updateButtonsIfNeeded() {
    int currentCaseSize = boardGame.getcaseSize();
    int fontsize = currentCaseSize *6/10;
    if (currentCaseSize != lastCaseSize || boardGame.getHeight() != lastHeight || boardGame.getWidth() != lastWidth) {
      lastCaseSize = currentCaseSize;
      lastWidth = boardGame.getWidth();
      lastHeight = boardGame.getHeight();
      fontsize = currentCaseSize *6/10;
      buttons.clear(); // delete old button

      int positionButtonX = boardGame.getWidth() / 2 - currentCaseSize * 4;

      buttons.add(new MyButton(positionButtonX,
          lastHeight / 3,
          currentCaseSize * 8,
          currentCaseSize * 2,
          "View Game", fontsize, () -> boardGame.setState(State.BOARDGAME_VIEW)));
      buttons.add(new MyButton(positionButtonX,
          lastHeight / 3 + currentCaseSize * 2,
          currentCaseSize * 8,
          currentCaseSize * 2,
          "New Game", fontsize, () -> boardGame.setState(State.PLAYER_SELECTION)));
      buttons.add(new MyButton(positionButtonX,
          lastHeight / 3 + currentCaseSize * 4,
          currentCaseSize * 8,
          currentCaseSize * 2,
          "Save", fontsize, () -> boardGame.setState(State.SAVE)));
      buttons.add(new MyButton(positionButtonX,
          lastHeight / 3 + currentCaseSize * 6,
          currentCaseSize * 8,
          currentCaseSize * 2,
          "Load", fontsize, () -> boardGame.setState(State.LOADING)));
      buttons.add(new MyButton(positionButtonX,
          lastHeight / 3 + currentCaseSize * 8,
          currentCaseSize * 8,
          currentCaseSize * 2,
          "Return to Menu", fontsize, () -> boardGame.setState(State.MAIN_MENU)));
    }
  }

  public void drawGameOver(Graphics2D g2d) {
    updateButtonsIfNeeded();
    gameBoard.DrawViewBoard(g2d);
    DrawMessageVictory(g2d);
    for (MyButton button : buttons) {
      button.draw(g2d,false);
    }
  }

  private void DrawMessageVictory(Graphics2D g2d) {
    int winner = boardGame.getGameFile().modele.getWinningPlayer();
    // draw color of the winner
    if(firstTime){
      player = boardGame.getGameFile().player2Name;
      colorWinner = new Color(255, 0, 0, 80);
      if (winner == 1) {
        player = boardGame.getGameFile().player1Name;
        colorWinner = new Color(0, 0, 255, 80);
      }
      firstTime = false;
    }
    g2d.setColor(colorWinner);
    g2d.fillRect(0, 0, boardGame.getWidth(), boardGame.getHeight());
    // draw message of victory
    g2d.setColor(OurConfiguration.FontColor());
    g2d.setFont(new Font("Adwaita Mono", Font.BOLD, boardGame.getcaseSize() * 2));
    String message = player + " has won!";
    FontMetrics fontMetrics = g2d.getFontMetrics();
    int messageLargeur = fontMetrics.stringWidth(message);
    g2d.drawString(message, (boardGame.getWidth() - messageLargeur) / 2, boardGame.getHeight() / 4);
    
  }

  public List<MyButton> getButtons() {
    return buttons;
  }
}
