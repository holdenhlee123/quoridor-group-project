package View;

import Global.State;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JEditorPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public class HelpState {

    private List<MyButton> buttons;
    private Game gameBoard;
    private int lastCaseSize = -1;
    private VoidBoard voidBoard;


    static JScrollPane textArea;
    private static JPanel panelHelp;
    private static JEditorPane text;

    public HelpState(Game game) {
        gameBoard = game;
        this.buttons = new ArrayList<>();

        createHelpPanel();
        gameBoard.add(panelHelp); 
        panelHelp.setVisible(false);
    }

    private void updateButtonsIfNeeded() {
        int currentCaseSize = gameBoard.getcaseSize();
        if (currentCaseSize != lastCaseSize) {
            lastCaseSize = currentCaseSize;
            buttons.clear(); // delete old button

            MyButton temp = new MyButton(0, 0, gameBoard.getWidthGame(), gameBoard.getHeightGame(), "  ", 0, () -> gameBoard.setState(State.BOARDGAME));
            temp.setDefaultColor(new Color(255, 255, 255, 0));
            temp.setHoverColor(new Color(255,255,255,0));
            buttons.add(temp);

            buttons.add(new MyButton( (gameBoard.getWidth() - (currentCaseSize * 3)),
                                    (gameBoard.getHeight() - (currentCaseSize * 3)),
                                    currentCaseSize * 2, currentCaseSize * 2,
                    "?", currentCaseSize, () -> gameBoard.setState(State.BOARDGAME)
            ));
            updatePanelBounds();
        }
    }

    public void drawHelp(Graphics2D g2d){
        updateButtonsIfNeeded();

        this.voidBoard = new VoidBoard(gameBoard);
        String name_P1 = gameBoard.getGameFile().player1Name;
        String name_P2 = gameBoard.getGameFile().player2Name;
        voidBoard.drawVoidBoard(g2d, name_P1, name_P2);
        panelHelp.setVisible(true);

        for (MyButton button : buttons) {
            if(button.getString().equals("?")){
                button.draw_circle(g2d);
            } else {
                button.draw(g2d);
            }
        }
    }

    private void createHelpPanel(){
        panelHelp = new JPanel(null);
        text = new JEditorPane();
        text.setContentType("text/html");
        String helpText = "<html><body>" +
                "<strong>Quoridor</strong> est un jeu strategie où vous devez atteindre l'autre côté du plateau avant votre adversaire.<br><br>" +
                "<b>Votre objectif</b> : atteindre le côté opposé.<br><br>" +
                "<b>Déroulement d'un tour :</b><br>" +
                "À chaque tour, un joueur choisit d'effectuer <b>une des deux</b> actions parmi les suivantes :<br>" +
                "- <b>Se déplacer</b><br>" +
                "- <b>Poser un mur</b> sur le terrain pour ralentir son adversaire.<br><br>" +
                "<b>Raccourcis des commandes :</b><br>" +
                "- <b>Ctrl + Z</b> : Annuler le dernier coup<br>" +
                "- <b>Ctrl + Y</b> : Refaire le dernier coup<br>" +
                "- <b>Ctrl + S</b> : Sauvegarder la partie<br>" +
                "- <b>Ctrl + O</b> : Charger une partie<br>" +
                "- <b>M</b> : Afficher les coups précédents<br>" +
                "- <b>H</b> : Afficher ou cacher l'aide<br>" +
                "- <b>V</b> : Afficher le jeu une fois la partie terminée<br>" +
                "- <b>Escape</b> : Ouvrir le menu<br>" +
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

        textArea.setBounds(0, 0 , panelHelp.getWidth(), panelHelp.getHeight());
        text.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
        text.setFont( new Font("Arial", Font.PLAIN, gameBoard.getcaseSize()/2));
        text.setCaretPosition(0);
    }

    public List<MyButton> getButtons(){
        return buttons;
    }

    public void setVisible(boolean visible) {
        panelHelp.setVisible(visible);
    }
}