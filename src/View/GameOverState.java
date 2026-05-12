package View;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import Global.State;
import java.awt.Graphics;

public class GameOverState {
    private final List<MyButton> buttons;
    private final Game boardGame;
    private int lastCaseSize = -1;

    public GameOverState(Game game) {
        this.boardGame = game;
        this.buttons = new ArrayList<>();
    }

    private void updateButtonsIfNeeded() {
        int currentCaseSize = boardGame.getcaseSize();
        int fontsize = 20;
        if (currentCaseSize != lastCaseSize) {
            lastCaseSize = currentCaseSize;
            buttons.clear(); // delete old button

            int positionButtonX = boardGame.getWidth()/2 - currentCaseSize * 3;

            buttons.add(new MyButton( positionButtonX,
                                    currentCaseSize /2 + currentCaseSize*8,
                                    currentCaseSize * 6,
                                    currentCaseSize * 2,
                                    "View Game", fontsize, () -> boardGame.setState(State.BOARDGAME_VIEW)
            ));

            buttons.add(new MyButton( positionButtonX,
                                    currentCaseSize /2 + currentCaseSize*10,
                                    currentCaseSize * 6,
                                    currentCaseSize * 2,
                                    "New Game", fontsize, () -> boardGame.setState(State.PLAYER_SELECTION)
            ));
            buttons.add(new MyButton( positionButtonX,
                                    currentCaseSize /2 + currentCaseSize*12,
                                    currentCaseSize * 6,
                                    currentCaseSize * 2,
                                    "Save", fontsize, () -> boardGame.setState(State.SAVE)
            ));
            buttons.add(new MyButton( positionButtonX,
                                        currentCaseSize /2 + currentCaseSize*14,
                                        currentCaseSize * 6,
                                        currentCaseSize * 2,
                                        "Load", fontsize, () -> boardGame.setState(State.LOADING)
            ));
            buttons.add(new MyButton( positionButtonX,
                                    currentCaseSize /2 + currentCaseSize*16,
                                    currentCaseSize * 6,
                                    currentCaseSize * 2,
                                    "Return to Menu", fontsize, () -> boardGame.setState(State.MAIN_MENU)
            ));
        }
    }

    public void drawGameOver(Graphics2D g2d) {
        DrawMessageVictory(g2d);
        updateButtonsIfNeeded();
        // TODO DRAW LAST CONFIGURATION OF GAME
        for (MyButton button : buttons) {
            if(button.getString().equals("≡")){
                button.draw_circle(g2d);
            }else {
                button.draw(g2d);
            }
        }
    }

    private void DrawMessageVictory(Graphics2D g2d){
        Graphics g = (Graphics) g2d;
        int winner = boardGame.getGameFile().modele.getWinningPlayer(); 
        // draw message of victory
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, boardGame.getcaseSize()*2));
        String message = "Player " + winner + " has won !";
        FontMetrics fontMetrics = g2d.getFontMetrics();
        int messageLargeur = fontMetrics.stringWidth(message);
        g2d.drawString(message, (boardGame.getWidth() - messageLargeur) /2, boardGame.getHeight() / 4);
        // draw color of the winner
        if(winner == 1){
            g2d.setColor(new Color(0,0,255, 80));
        } else {
            g2d.setColor(new Color(255, 0, 0, 80));
        }
        g2d.fillRect(0, 0, boardGame.getWidth(), boardGame.getHeight());
    }

    public List<MyButton> getButtons(){
        return buttons;
    }
}
