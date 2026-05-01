package View;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;
import Global.State;

import Controller.Mouse;

public class GameBoard_State {
    private List<MyButton> buttons;
    private Game gameBoard;
    int lastCaseSize = -1;

    public GameBoard_State(Game game){
        this.gameBoard = game;
        this.buttons = new ArrayList<>();
        new Mouse(buttons, game);
    }

    private void updateButtonsIfNeeded() {
        int currentCaseSize = gameBoard.getcaseSize();
        if (currentCaseSize != lastCaseSize) {
            lastCaseSize = currentCaseSize;
            buttons.clear(); // delete old button

            buttons.add(new MyButton( currentCaseSize / 2, currentCaseSize / 2, currentCaseSize * 2, currentCaseSize * 2,
                    "≡", () -> gameBoard.setState(State.GAME_OPTIONS)
                ));

            buttons.add(new MyButton((gameBoard.getWidth() - (currentCaseSize * 3)),
                                    currentCaseSize / 2, currentCaseSize * 2, currentCaseSize * 2,
                    "?", () -> gameBoard.setState(State.HELP)
                ));

            buttons.add(new MyButton(currentCaseSize * 3, gameBoard.getHeight() - (currentCaseSize * 5),
                                     currentCaseSize, currentCaseSize,
                    "<", null
                ));

            buttons.add(new MyButton(currentCaseSize * 6, gameBoard.getHeight() - (currentCaseSize * 5),
                                    currentCaseSize, currentCaseSize,
                    ">", null
                ));

            buttons.add(new MyButton(gameBoard.getWidth() - (currentCaseSize * 5), (gameBoard.getHeight() - (currentCaseSize * 4)),
                                     currentCaseSize*3, currentCaseSize*3,
                                "AI's HELP", null
                ));
        }

    }

    public void drawGameBoard(Graphics2D g2d){
        updateButtonsIfNeeded();
        int currentCaseSize = gameBoard.getcaseSize();
        int square_side = currentCaseSize * 16;

        // outline of the board
        g2d.setColor(Color.GREEN);
        g2d.drawRect((gameBoard.getWidth() / 2) - (square_side /2), currentCaseSize * 3, square_side, square_side);
        
        // place for player 1 and player 2's names
        square_side = currentCaseSize*10;
        g2d.setColor(Color.RED);
        g2d.drawRect((gameBoard.getWidth()/2) - (square_side / 2), 0, square_side, currentCaseSize * 2);

        g2d.setColor(Color.BLUE);
        g2d.drawRect((gameBoard.getWidth()/2) - (square_side / 2), (gameBoard.getHeight()-(currentCaseSize * 2)),
                    square_side, currentCaseSize * 2);

        for (MyButton button : buttons) {
            button.draw_circle(g2d);
        }
    }


}
