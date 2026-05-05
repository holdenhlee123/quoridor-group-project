package View;

import Controller.Mouse;
import Global.*;
import Structures.Gamefile;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class ChoosePlayer_State {
    private List<MyButton> buttons;
    private Game gameMenuPrincipal;
    private int lastCaseSize = -1;
    private int currentCaseSize;

    private JPanel mainPanel;
    private JTextField player1, player2;
    private JComboBox<String> choicePlayer1, choicePlayer2;
    private String[] playerList = {"Humain", "IA random", "IA facile", "IA moyenne", "IA difficile"};
    private JButton doneButton;
    private JPanel panelName, panelNameChoice, panelDone;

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
        if (currentCaseSize != lastCaseSize) {
            lastCaseSize = currentCaseSize;
            buttons.clear();

            buttons.add(new MyButton(0, 0, currentCaseSize * 6, currentCaseSize * 2, "Return to menu", 
                            20, () -> gameMenuPrincipal.setState(State.MAIN_MENU) ));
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
        //TODO draw boardgame !
        mainPanel.setVisible(true);

        g2d.setColor(new Color(255, 102, 204, 75)); // TODO change color when we decide on a palette
        g2d.fillRect(currentCaseSize * 2, 0, gameMenuPrincipal.getWidthGame(), currentCaseSize * 2);
        g2d.fillRect(0, currentCaseSize * 2, gameMenuPrincipal.getWidthGame(), gameMenuPrincipal.getHeightGame());

        for (MyButton button : buttons) {
            button.draw(g2d);
        }
    }

    private void createPlayerSelectionPanel() {
        mainPanel = new JPanel();
        mainPanel.setLayout(new GridLayout(3, 1));
        mainPanel.setFocusable(false);

        mainPanel.setBounds(0, 0, 1, 1); // temporary dimension

        player1 = new JTextField();
        player2 = new JTextField();
        player1.setBorder(BorderFactory.createTitledBorder("Nom joueur 1"));
        player2.setBorder(BorderFactory.createTitledBorder("Nom joueur 2"));

        choicePlayer1 = new JComboBox<>(playerList);
        choicePlayer2 = new JComboBox<>(playerList);

        String dText = "Done";
        doneButton = new JButton(dText);
        doneButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (player1.getText().isEmpty()) {
                    player1.setText("Joueur 1");
                }
                if (player2.getText().isEmpty()) {
                    player2.setText("Joueur 2");
                }if(!(player1.getText().isEmpty())){
                    gameMenuPrincipal.player_config.setPlayer1Name(player1.getText());
                }if(!(player1.getText().isEmpty())){
                    gameMenuPrincipal.player_config.setPlayer2Name(player2.getText());
                }
                gameMenuPrincipal.player_config.setPlayer1Type(choicePlayer1.getSelectedIndex());
                gameMenuPrincipal.player_config.setPlayer2Type(choicePlayer2.getSelectedIndex());

                System.out.println("Le Joueur 1 de nom : " + gameMenuPrincipal.player_config.getPlayer1Name() + ". Et est de type : " + choicePlayer1.getSelectedItem().toString());
                System.out.println("Le Joueur 2 de nom : " + gameMenuPrincipal.player_config.getPlayer2Name() + ". Et est de type : " + choicePlayer2.getSelectedItem().toString());

                gameMenuPrincipal.setGame(new Gamefile(gameMenuPrincipal.player_config.getPlayer1Name(), gameMenuPrincipal.player_config.getPlayer2Name(),
                                            getNumTypePlayer(choicePlayer1.getSelectedItem().toString()), getNumTypePlayer(choicePlayer2.getSelectedItem().toString()),
                                            true));

                mainPanel.setVisible(false);
                gameMenuPrincipal.setState(State.BOARDGAME);
            }
        });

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

        panelDone = new JPanel();
        panelDone.add(doneButton);
        mainPanel.add(panelDone);
    }

    public void setVisible(boolean visible) {
        mainPanel.setVisible(visible);
    }

    public List<MyButton> getButtons(){
        return buttons;
    }

    private int getNumTypePlayer(String Type){
        switch (Type){
            case "Humain" :
                return -1;
            case "IA random" :
                return 0;
            case "IA facile" :
                return 1;
            case "IA moyenne" :
                return 2;
            case "IA difficile" :
                return 3;
            default:
                break;
        }
        return -2;
    }
}