package AI;

import Modele.QuoridorModele;
import Structures.*;

public abstract class AI {
	QuoridorModele currentState;
	// exprime l'état actuel du jeu
	protected int playerNum;
	
	public void loadState(QuoridorModele s) {
		try {
			this.currentState = s.clone();
		} catch (CloneNotSupportedException e) {
			e.printStackTrace();
		}
	}
	
	public Turn getTurn() throws InterruptedException {
		System.err.println("getTurn() non implémenté");
		return null;
	}

	public void setNumPlayer(int num) {
		this.playerNum = num;
	}
}
