package View;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JEditorPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import Global.OurConfiguration;
import Global.State;

public class HelpState {

  private List<MyButton> buttons, buttonsMenu;
  private Game gameBoard;
  private int lastCaseSize = -1;
  private VoidBoard voidBoard;

  static JScrollPane textArea;
  private static JPanel panelHelp;
  private static JEditorPane text;

  public HelpState(Game game) {
    gameBoard = game;
    this.buttons = new ArrayList<>();
    this.buttonsMenu = new ArrayList<>();

    createHelpPanel();
    gameBoard.add(panelHelp);
    panelHelp.setVisible(false);
  }

  private void updateButtonsIfNeeded() {
    int currentCaseSize = gameBoard.getcaseSize();
    int buttonXSoThatItIsAtTheMiddle = (gameBoard.getWidth() - (currentCaseSize * 6)) / 2;
    int buttonYSoThatItIsBelowTheTitle = (gameBoard.getHeight() - currentCaseSize * 6) + currentCaseSize * 2;
    int fontsize = currentCaseSize * 6 / 10;
    if (currentCaseSize != lastCaseSize) {
      lastCaseSize = currentCaseSize;
      buttons.clear(); // delete old button

      buttons.add(new MyButton((gameBoard.getWidth() - (currentCaseSize * 5 / 2)),
          (gameBoard.getHeight() - (currentCaseSize * 5 / 2)),
          currentCaseSize * 2, currentCaseSize * 2,
          "?", currentCaseSize,
          () -> gameBoard.setState(State.BOARDGAME)));

      buttons.add(new MyButton((gameBoard.getWidth() - (currentCaseSize * 5 / 2)),
          currentCaseSize / 2,
          currentCaseSize * 2,
          currentCaseSize * 2,
          "≡", currentCaseSize, () -> gameBoard.setState(State.GAME_OPTIONS)));

      MyButton temp = new MyButton(0, 0, gameBoard.getWidthGame(), gameBoard.getHeightGame(), "_", 0,
          () -> gameBoard.setState(State.BOARDGAME));
      temp.setDefaultColor(new Color(255, 255, 255, 0));
      temp.setHoverColor(new Color(255, 255, 255, 0));
      buttons.add(temp);

      buttonsMenu.add(new MyButton(buttonXSoThatItIsAtTheMiddle,
          buttonYSoThatItIsBelowTheTitle,
          currentCaseSize * 6,
          currentCaseSize * 2,
          "Return", fontsize,
          () -> {
            gameBoard.setState(State.OPTIONS);
          }));

      updatePanelBounds();
    }
  }

  public void drawHelp(Graphics2D g2d) {
    updateButtonsIfNeeded();

    if (gameBoard.getGameFile() == null) {
      drawHelpMenu(g2d);
      return;
    }

    this.voidBoard = new VoidBoard(gameBoard);
    String name_P1 = gameBoard.getGameFile().player1Name;
    String name_P2 = gameBoard.getGameFile().player2Name;
    voidBoard.drawVoidBoard(g2d, name_P1, name_P2);

    panelHelp.setVisible(true);

    for (MyButton button : buttons) {
      if (button.getString().equals("?") || button.getString().equals("≡")) {
        button.draw_circle(g2d);
      } else {
        button.draw(g2d, true);
      }
    }
  }

  public void drawHelpMenu(Graphics2D g2d) {
    g2d.drawImage(Images.backgroundMainMenu, 0, 0, gameBoard.getWidth(), gameBoard.getHeight(), null);

    panelHelp.setVisible(true);

    g2d.setColor(OurConfiguration.FontColor());
    for (MyButton button : buttonsMenu) {
      if (button.getString().equals("Return")) {
        button.draw(g2d, false);
      }
    }
  }

  private void createHelpPanel() {
    panelHelp = new JPanel(null);
    text = new JEditorPane();
    text.setContentType("text/html");
    // ------- Regles fournis dans le livret Quoridor de Gigamic. ------
    // https://www.gigamic.com/jeux-a-deux/75-quoridor-3421273322915.html
    String helpText = "<html><body>" +
        "<h1>Quoridor Rules</h1>" +

        "<h2>Goal</h2>" +
        "<p>The first player who reaches one of the 9 squares opposite his base line is the winner.</p>" +

        "<h2>The course of a round</h2>" +
        "<p>At the start, each player has his pawn in the centre on their side of the board, they also have 10 walls each.</p>"
        +
        "<p>The first player is decided randomly.</p>" +
        "<p>Each player in turn, chooses to move his pawn (drag and drop or click) or to put up one of his wall (click on a gap between two cases).</p>"
        +
        "<p>When out of walls, the player must move his pawn.</p>" +

        "<h2>Pawn moves</h2>" +
        "<p>The pawns are moved one square at a time, horizontally or vertically, forwards or backwards.</p>" +
        "<p>The pawns can not move pass walls.</p>" +

        "<h2>Positioning of the walls</h2>" +
        "<p>The walls must be placed between 2 sets of 2 squares.</p>" +
        "<p>The walls can be used to facilitate the player’s progress or to impede that of the opponent, however, an access to the goal line for each player must always be left open.</p>"
        +

        "<h2>Face to face</h2>" +
        "<p>When two pawns face each other on neighbouring squares which are not separated by a wall, the player whose turn it is can jump the opponent’s pawn (and place himself behind him), thus advancing an extra square. If there is a wall behind the said pawn, the player can place his pawn to the left or the right of the other pawn. This action can be blocked if there is an extra wall in between the opponent tile and the destination tile.</p>"
        +

        "<p class=\"source\">Rules coming from Quoridor sold by Gigamic</p>" +

        "<h3>Raccourcis des commandes :</h3>" +
        "- <b>Ctrl + Z or Left Arrow</b> : Undo the last move<br>" +
        "- <b>Ctrl + Y or Right Arrow</b> : redo the last move<br>" +
        "- <b>Ctrl + S</b> : Save the game<br>" +
        "- <b>Ctrl + O</b> : Load the game<br>" +
        "- <b>M</b> : Show or hide the preview of valid pawn moves<br>" +
        "- <b>H</b> : Show or hide the hint<br>" +
        "- <b>V</b> : Display the game after it's finished<br>" +
        "- <b>Escape</b> : Open the menu and close it<br>" +
        "</body></html>";
    text.setText(helpText);

    text.setEditable(false);
    textArea = new JScrollPane(text);
    textArea.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
    textArea.setBounds(0, 0, 400, 300); // dimensions temporaires, mises à jour dans setSize()

    panelHelp.setBounds(100, 100, 400, 300);
    textArea.setVisible(true);
    panelHelp.setVisible(false);
    panelHelp.add(textArea);
  }

  private void updatePanelBounds() {
    int panelWidth = gameBoard.getWidthGame() / 2;
    int panelHeight = gameBoard.getHeightGame() / 2;
    int x = (gameBoard.getWidthGame() - panelWidth) / 2;
    int y = (gameBoard.getHeightGame() - panelHeight) / 2;
    panelHelp.setBounds(x, y, panelWidth, panelHeight);

    textArea.setBounds(0, 0, panelHelp.getWidth(), panelHelp.getHeight());
    text.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
    text.setFont(new Font("Times New Roman", Font.PLAIN, gameBoard.getcaseSize() / 2));
    text.setCaretPosition(0);
  }

  public List<MyButton> getButtons(boolean menu) {
    if (menu) {
      return buttonsMenu;
    }
    return buttons;
  }

  public void setVisible(boolean visible) {
    panelHelp.setVisible(visible);
  }
}
