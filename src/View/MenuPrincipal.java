package View;

import Global.State;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class MenuPrincipal {
    private List<MyButton> buttons;
    private Game gameMenuPrincipal;
    private int lastCaseSize = -1;

    public MenuPrincipal(Game game) {
        this.gameMenuPrincipal = game;
        this.buttons = new ArrayList<>();
    }

    private void updateButtonsIfNeeded() {
        int currentCaseSize = gameMenuPrincipal.getcaseSize();
        int fontsize = 20;
        if (currentCaseSize != lastCaseSize) {
            lastCaseSize = currentCaseSize;
            buttons.clear(); // delete old button

            // redraw all the button
            buttons.add(new MyButton( currentCaseSize * 2, currentCaseSize * 3, currentCaseSize * 6, currentCaseSize * 2, "New Game", fontsize,
                () -> gameMenuPrincipal.setState(State.PLAYER_SELECTION)
            ));
            buttons.add(new MyButton( currentCaseSize * 2, currentCaseSize * 6, currentCaseSize * 6, currentCaseSize * 2, "Load", fontsize,
                () -> gameMenuPrincipal.setState(State.LOADING)
            ));
            // TODO need to change GAME_OPTION to OPTION because is not the same state !
            buttons.add(new MyButton( currentCaseSize * 2, currentCaseSize * 9, currentCaseSize * 6, currentCaseSize * 2, "Option", fontsize,
                () -> gameMenuPrincipal.setState(State.GAME_OPTIONS)
            ));
            buttons.add(new MyButton( currentCaseSize * 2, currentCaseSize * 12, currentCaseSize * 6, currentCaseSize * 2, "Credit", fontsize,
                () -> gameMenuPrincipal.setState(State.CREDITS)
            ));
            buttons.add(new MyButton( currentCaseSize * 2, currentCaseSize * 15, currentCaseSize * 6, currentCaseSize * 2, "Quit", fontsize,
                () -> gameMenuPrincipal.setState(State.QUIT)
            ));
        }
    }

    public void drawMainMenu(Graphics2D g2d) {
        // TODO Update the image of the background
        updateButtonsIfNeeded();

        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, gameMenuPrincipal.getcaseSize() * 4));
        int titleWidth = g2d.getFontMetrics().stringWidth("Quoridor");
        g2d.drawString("Quoridor", (gameMenuPrincipal.getWidth() - titleWidth) / 2, gameMenuPrincipal.getcaseSize() * 4);

        for (MyButton button : buttons) {
            button.draw(g2d);
        }
    }

    public List<MyButton> getButtons(){
        return buttons;
    }
}