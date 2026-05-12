package View;

import Global.State;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class GameOptions {
    private List<MyButton> buttons;
    private Game boardGame;
    private int lastCaseSize = -1;
    private VoidBoard voidBoard;
    private GameBoard_State gameBoard_State;
    private boolean lastPreview = false;

    public GameOptions(Game game, GameBoard_State gameBoard_State) {
        this.boardGame = game;
        this.buttons = new ArrayList<>();
        this.gameBoard_State = gameBoard_State;
    }

    private void updateButtonsIfNeeded() {
        int currentCaseSize = boardGame.getcaseSize();
        int fontsize = 20;
        if (currentCaseSize != lastCaseSize || lastPreview != gameBoard_State.get_ShowPlayerPreview() ) {
            lastCaseSize = currentCaseSize;
            lastPreview = gameBoard_State.get_ShowPlayerPreview();

            buttons.clear(); // delete old button

            int positionButtonX = (boardGame.getWidth() - currentCaseSize * 9);

            // redraw all the button
            buttons.add(new MyButton( (boardGame.getWidth() - (currentCaseSize *3)),
                                    currentCaseSize / 2,
                                    currentCaseSize * 2,
                                    currentCaseSize * 2,
                    "≡", currentCaseSize, () -> boardGame.setState(State.BOARDGAME)
            ));

            buttons.add(new MyButton( positionButtonX,
                                    currentCaseSize /2,
                                    currentCaseSize * 6,
                                    currentCaseSize * 2,
                                    "Resume Game", fontsize, () -> boardGame.setState(State.BOARDGAME)
            ));

            buttons.add(new MyButton( positionButtonX,
                                    currentCaseSize /2 + currentCaseSize*2,
                                    currentCaseSize * 6,
                                    currentCaseSize * 2,
                                    "New Game", fontsize, () -> boardGame.setState(State.PLAYER_SELECTION)
            ));
            buttons.add(new MyButton( positionButtonX,
                                    currentCaseSize /2 + currentCaseSize*4,
                                    currentCaseSize * 6,
                                    currentCaseSize * 2,
                                    "Save", fontsize, () -> boardGame.setState(State.SAVE)
            ));
            buttons.add(new MyButton( positionButtonX,
                                        currentCaseSize /2 + currentCaseSize*6,
                                        currentCaseSize * 6,
                                        currentCaseSize * 2,
                                        "Load", fontsize, () -> boardGame.setState(State.LOADING)
            ));

            buttons.add(new MyButton( positionButtonX,
                                    currentCaseSize /2 + currentCaseSize*8,
                                    currentCaseSize * 6,
                                    currentCaseSize * 2,
                                    gameBoard_State.get_ShowPlayerPreview() ? "Hide Preview" : "Show Preview",
                                    fontsize, () -> { gameBoard_State.set_ShowPlayerPreview(!gameBoard_State.get_ShowPlayerPreview()); }
            ));

            buttons.add(new MyButton( positionButtonX,
                                    currentCaseSize /2 + currentCaseSize*10,
                                    currentCaseSize * 6,
                                    currentCaseSize * 2,
                                    "Return to Menu", fontsize, () -> boardGame.setState(State.MAIN_MENU)
            ));

            MyButton temp = new MyButton(0, 0, boardGame.getWidthGame(), boardGame.getHeightGame(), "  ", 0, () -> boardGame.setState(State.BOARDGAME));
            temp.setDefaultColor(new Color(255, 255, 255, 0));
            temp.setHoverColor(new Color(255,255,255,0));
            buttons.add(temp);
        }
    }

    public void drawGameOptions(Graphics2D g2d) {
        updateButtonsIfNeeded();

        this.voidBoard = new VoidBoard(boardGame);
        String name_P1 = boardGame.getGameFile().player1Name;
        String name_P2 = boardGame.getGameFile().player2Name;
        voidBoard.drawVoidBoard(g2d, name_P1, name_P2);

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