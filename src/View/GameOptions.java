package View;

import Global.State;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class GameOptions {
    private List<MyButton> buttons;
    private Game gameMenuPrincipal;
    private int lastCaseSize = -1;

    public GameOptions(Game game) {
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
            buttons.add(new MyButton( currentCaseSize * 2, currentCaseSize * 6, currentCaseSize * 6, currentCaseSize * 2, "Save", fontsize,
                null
            ));
            buttons.add(new MyButton( currentCaseSize * 2, currentCaseSize * 9, currentCaseSize * 6, currentCaseSize * 2, "Load", fontsize,
                () -> gameMenuPrincipal.setState(State.LOADING)
            ));
            buttons.add(new MyButton( currentCaseSize * 2, currentCaseSize * 12, currentCaseSize * 6, currentCaseSize * 2, "Preview", fontsize,
                null
            ));
            buttons.add(new MyButton( currentCaseSize * 2, currentCaseSize * 15, currentCaseSize * 6, currentCaseSize * 2, "Return to Menu", fontsize,
                () -> gameMenuPrincipal.setState(State.MAIN_MENU)
            ));
        }
    }

    public void drawGameOptions(Graphics2D g2d) {
        updateButtonsIfNeeded();

        g2d.drawRect(0,0,gameMenuPrincipal.getWidth(), gameMenuPrincipal.getHeight());

        for (MyButton button : buttons) {
            button.draw(g2d);
        }
    }

    public List<MyButton> getButtons(){
        return buttons;
    }

}