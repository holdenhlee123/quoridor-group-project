package View;

import Global.State;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class GameOptions {
    private List<MyButton> buttons;
    private Game boardGame;
    private int lastCaseSize = -1;

    public GameOptions(Game game) {
        this.boardGame = game;
        this.buttons = new ArrayList<>();
    }

    private void updateButtonsIfNeeded() {
        int currentCaseSize = boardGame.getcaseSize();
        int fontsize = 20;
        if (currentCaseSize != lastCaseSize) {
            lastCaseSize = currentCaseSize;
            buttons.clear(); // delete old button

            int positionButtonX = currentCaseSize * 2 + currentCaseSize/2;

            // redraw all the button
            buttons.add(new MyButton( currentCaseSize / 2, currentCaseSize / 2, currentCaseSize * 2, currentCaseSize * 2,
                    "≡", 50, () -> boardGame.setState(State.BOARDGAME)
            ));
            buttons.add(new MyButton( positionButtonX, currentCaseSize /2, currentCaseSize * 6, currentCaseSize * 2, "New Game", fontsize,
                () -> boardGame.setState(State.PLAYER_SELECTION)
            ));
            // TODO Make the function to save
            buttons.add(new MyButton( positionButtonX, currentCaseSize /2 + currentCaseSize*2, currentCaseSize * 6, currentCaseSize * 2, "Save", fontsize,
                null
            ));
            buttons.add(new MyButton( positionButtonX, currentCaseSize /2 + currentCaseSize*4, currentCaseSize * 6, currentCaseSize * 2, "Load", fontsize,
                () -> boardGame.setState(State.LOADING)
            ));
            //TODO Need to do function to show or not the preview and change the texte "Preview : True" or "Preview : False"
            buttons.add(new MyButton( positionButtonX, currentCaseSize /2 + currentCaseSize*6, currentCaseSize * 6, currentCaseSize * 2, "Preview", fontsize,
                null
            ));
            buttons.add(new MyButton( positionButtonX, currentCaseSize /2 + currentCaseSize*8, currentCaseSize * 6, currentCaseSize * 2, "Return to Menu", fontsize,
                () -> boardGame.setState(State.MAIN_MENU)
            ));
        }
    }

    public void drawGameOptions(Graphics2D g2d) {
        updateButtonsIfNeeded();

        g2d.setColor(new Color(0,0,0, 125));
        g2d.drawRect(0,0,boardGame.getWidth(), boardGame.getHeight());

        for (MyButton button : buttons) {
            if(button.getString().equals("≡")){
                button.draw_circle(g2d);
            }else {
                button.draw(g2d);
            }
        }
    }

    public List<MyButton> getButtons(){
        return buttons;
    }

}