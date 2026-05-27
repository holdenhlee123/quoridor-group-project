package View;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;

import Global.State;
import Structures.Gamefile;

public class ChoosePlayer_State {
  private List<MyButton> buttons;
  private Game gameMenuPrincipal;
  private VoidBoard voidBoard;
  private int lastCaseSize = -1;
  private int lastHeight = -1;
  private int lastWidth = -1;
  private int currentCaseSize;
  private String player1Name, player2Name;

  private JPanel mainPanel;
  private JTextField player1, player2;
  private JComboBox<String> choicePlayer1, choicePlayer2;
  private String[] playerList = { "Human", "IA random", "IA easy", "IA medium", "IA hard" };
  private JButton doneButton;
  private JButton tutoButton;
  private JPanel panelName, panelNameChoice, tutoPanel;

  public ChoosePlayer_State(Game game) {
    this.gameMenuPrincipal = game;
    this.buttons = new ArrayList<>();
    this.currentCaseSize = game.getcaseSize();

    createPlayerSelectionPanel();
    gameMenuPrincipal.add(mainPanel);
    mainPanel.setVisible(false);
  }

  private void updateButtonsIfNeeded() {
    currentCaseSize = gameMenuPrincipal.getcaseSize();
    if (lastCaseSize != gameMenuPrincipal.getcaseSize() || lastWidth != gameMenuPrincipal.getWidth()
        || lastHeight != gameMenuPrincipal.getHeight()) {
      lastCaseSize = gameMenuPrincipal.getcaseSize();
      lastWidth = gameMenuPrincipal.getWidth();
      lastHeight = gameMenuPrincipal.getHeight();
      buttons.clear();
      buttons.add(new MyButton((gameMenuPrincipal.getWidth() - currentCaseSize * 6) / 2,
          (gameMenuPrincipal.getHeight() - currentCaseSize * 6) + currentCaseSize * 3, currentCaseSize * 6,
          currentCaseSize * 2, "Return", currentCaseSize * 6 / 10,
          () -> {
            if (gameMenuPrincipal.getGameFile() == null) {
              gameMenuPrincipal.setState(State.MAIN_MENU);
            } else {
              if (gameMenuPrincipal.getGameFile().modele.getWinningPlayer() != 0) {
                gameMenuPrincipal.setState(State.GAMEOVER);
              } else {
                gameMenuPrincipal.setState(State.GAME_OPTIONS);
              }
            }
          }));

      updatePanelBounds();
    }
  }

  private void updatePanelBounds() {
    int panelWidth = gameMenuPrincipal.getWidthGame() / 3;
    int panelHeight = gameMenuPrincipal.getHeightGame() / 3;
    int x = (gameMenuPrincipal.getWidthGame() - panelWidth) / 2;
    int y = (gameMenuPrincipal.getHeightGame() - panelHeight) / 2;
    mainPanel.setBounds(x, y, panelWidth, panelHeight);
  }

  public void drawPlayerSelection(Graphics2D g2d) {

    updateButtonsIfNeeded();

    this.voidBoard = new VoidBoard(gameMenuPrincipal);
    voidBoard.drawVoidBoard(g2d, "Player 1", "Player 2");

    mainPanel.setVisible(true);
    g2d.setColor(Color.WHITE);
    for (MyButton button : buttons) {
      button.draw(g2d, false);
    }
  }

  private void createPlayerSelectionPanel() {
    mainPanel = new JPanel();
    mainPanel.setLayout(new GridLayout(3, 1));
    mainPanel.setFocusable(false);

    mainPanel.setBounds(0, 0, 1, 1); // temporary dimension

    player1 = new JTextField();
    player2 = new JTextField();
    player1.setDocument(new JTextFieldLimit(9));
    player2.setDocument(new JTextFieldLimit(9));

    player1.setBorder(BorderFactory.createTitledBorder("Name Player 1"));
    player2.setBorder(BorderFactory.createTitledBorder("Name Player 2"));

    choicePlayer1 = new JComboBox<>(playerList);
    choicePlayer2 = new JComboBox<>(playerList);

    String dText = "Done";
    doneButton = new JButton(dText);
    doneButton.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        if (player1.getText().isEmpty()) {
          player1Name = "Player 1";
        } else {
          player1Name = player1.getText();
        }
        if (player2.getText().isEmpty()) {
          player2Name = "Player 2";
        } else {
          player2Name = player2.getText();
        }

        System.out.println(
            "Le Joueur 1 de nom : " + player1Name + ". Et est de type : " + choicePlayer1.getSelectedItem().toString());
        System.out.println(
            "Le Joueur 2 de nom : " + player2Name + ". Et est de type : " + choicePlayer2.getSelectedItem().toString());

        gameMenuPrincipal.setGame(new Gamefile(player1Name, player2Name,
            getNumTypePlayer(choicePlayer1.getSelectedItem().toString()),
            getNumTypePlayer(choicePlayer2.getSelectedItem().toString()),
            true));

        mainPanel.setVisible(false);
        gameMenuPrincipal.setState(State.BOARDGAME);
        gameMenuPrincipal.interruptAICalculation();
        gameMenuPrincipal.doAITurnIfNeeded();
      }
    });

    String tutoText = " I don't know how to play";
    tutoButton = new JButton(tutoText);
    tutoButton.addActionListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        if (player1.getText().isEmpty()) {
          player1Name = "Player 1";
        } else {
          player1Name = player1.getText();
        }
        if (player2.getText().isEmpty()) {
          player2Name = "Player 2";
        } else {
          player2Name = player2.getText();
        }

        System.out.println(
            "Le Joueur 1 de nom : " + player1Name + ". Et est de type : " + choicePlayer1.getSelectedItem().toString());
        System.out.println(
            "Le Joueur 2 de nom : " + player2Name + ". Et est de type : " + choicePlayer2.getSelectedItem().toString());

        gameMenuPrincipal.setGame(new Gamefile(player1Name, player2Name,
            getNumTypePlayer(choicePlayer1.getSelectedItem().toString()),
            getNumTypePlayer(choicePlayer2.getSelectedItem().toString()),
            true));

        mainPanel.setVisible(false);
        gameMenuPrincipal.setState(State.TUTORIAL);
      }
    });

    mainPanel.setLayout(new GridLayout(0, 1));

    panelName = new JPanel();
    panelName.setLayout(new GridLayout(1, 2));
    panelName.add(player1);
    panelName.add(player2);
    mainPanel.add(panelName);

    panelNameChoice = new JPanel();
    panelNameChoice.setLayout(new GridLayout(1, 2));
    panelNameChoice.add(choicePlayer1);
    panelNameChoice.add(choicePlayer2);
    mainPanel.add(panelNameChoice);

    tutoPanel = new JPanel();
    tutoPanel.add(tutoButton, BorderLayout.SOUTH);
    mainPanel.add(tutoPanel);
    JPanel donePanel = new JPanel();
    donePanel.add(doneButton);
    mainPanel.add(donePanel);
  }

  public void setVisible(boolean visible) {
    mainPanel.setVisible(visible);
  }

  public List<MyButton> getButtons() {
    return buttons;
  }

  private int getNumTypePlayer(String Type) {
    switch (Type) {
      case "Human":
        return -1;
      case "IA random":
        return 0;
      case "IA easy":
        return 1;
      case "IA medium":
        return 2;
      case "IA hard":
        return 3;
      default:
        break;
    }
    return -2;
  }
}
