package Controller;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

import Global.State;
import Modele.QuoridorModele;
import View.Game;
import View.GameBoard_State;

public class Keyboard extends KeyAdapter{
    Game game;
    QuoridorModele model;
    GameBoard_State gameBoard_State;

    public Keyboard(Game mod){
        this.game = mod;
    }

    public void setModel(QuoridorModele model){
        this.model = model;
    }

    public void setGameBoard(GameBoard_State gameBoard_State){
        this.gameBoard_State = gameBoard_State;
    }

    @Override
    public void keyPressed(KeyEvent e){
        State currentState = game.getCurrentState();
        switch(e.getKeyCode()){
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_Z:
                if(currentState != State.BOARDGAME && currentState != State.BOARDGAME_VIEW) {
                    return;
                }
                if ( e.isControlDown() && e.getKeyCode() == KeyEvent.VK_Z){
                    model.undo();
                    model.clear_lastTurn();
                } else {
                    model.undo();
                    model.clear_lastTurn();
                }
                break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_Y:
                if(currentState != State.BOARDGAME && currentState != State.BOARDGAME_VIEW) {
                    return;
                }
                if (e.isControlDown() && e.getKeyCode() == KeyEvent.VK_Y){
                    model.redo();
                    model.clear_lastTurn();
                } else {
                    model.redo();
                    model.clear_lastTurn();
                }
                break;
            case KeyEvent.VK_S:
                if(currentState != State.BOARDGAME && currentState != State.BOARDGAME_VIEW) {
                    return;
                }
                if (e.isControlDown()){
                    game.setState(State.SAVE);
                }
                break;
            case KeyEvent.VK_O:
                if(currentState != State.BOARDGAME && currentState != State.BOARDGAME_VIEW) {
                    return;
                }
                if (e.isControlDown()){
                    game.setState(State.LOADING);
                }
                break;
            case KeyEvent.VK_H:
                if(currentState != State.BOARDGAME && currentState != State.BOARDGAME_VIEW && currentState != State.HELP) {
                    return;
                }
                if(currentState == State.HELP) {
                    game.setState(State.BOARDGAME);
                    return;
                }
                game.setState(State.HELP);
                break;
            case KeyEvent.VK_M:
                if(currentState != State.BOARDGAME && currentState != State.BOARDGAME_VIEW) {
                    return;
                }
                gameBoard_State.set_ShowPlayerPreview(!gameBoard_State.get_ShowPlayerPreview());
                break;
            case KeyEvent.VK_ESCAPE:
                if(currentState != State.BOARDGAME && currentState != State.BOARDGAME_VIEW && currentState != State.GAME_OPTIONS && currentState != State.HELP) {
                    return;
                }
                if(currentState == State.GAME_OPTIONS) {
                    if(game.getGameFile().modele.getWinningPlayer() == 0){
                        game.setState(State.BOARDGAME);
                        return;
                    }
                    game.setState(State.BOARDGAME_VIEW);
                    return;
                } else if (currentState == State.HELP){
                    if (game.getGameFile() != null){
                        game.setState(State.BOARDGAME);
                        return;
                    }
                    game.setState(State.OPTIONS);
                    return;
                }
                game.setState(State.GAME_OPTIONS);
                break;
            case KeyEvent.VK_V:
                if(currentState != State.BOARDGAME_VIEW && currentState != State.GAMEOVER) {
                    return;
                }
                if(currentState == State.GAMEOVER) {
                    game.setState(State.BOARDGAME_VIEW);
                    return;
                }
                game.setState(State.GAMEOVER);
                break;
            default :
                break;
        }
    }
}
