package Controller;

import Modele.QuoridorModele;
import View.Game;

public class ControllerMediator {
	Game game;
	QuoridorModele model;
	
	public ControllerMediator(Game game) {
		this.game = game;
	}
	
    public void setModel(QuoridorModele model){
        this.model = model;
    }
	
	public void undo() {
		game.interruptAICalculation();
		game.removeHint();
        if (model != null) {
            model.undo();
            model.clear_lastTurn();
        }
        game.doAITurnIfNeeded();
        game.repaint();
          
	}
	
	public void redo() {
		game.interruptAICalculation();
		game.removeHint();
        if (model != null) {
            model.redo();
            model.clear_lastTurn();
        }
        game.doAITurnIfNeeded();
        game.repaint();
	}
	
	public void hint() {
		game.interruptAICalculation(); //just in case
		game.removeHint();
		game.getHintIfNeeded();
        game.repaint();
	}
}
