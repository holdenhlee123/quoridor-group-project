package AI;

import Modele.QuoridorModele;
import Structures.*;

public abstract class AI {
	QuoridorModele currentState;
	// exprime l'état actuel du jeu
	int playerNum;
	
	public void loadState(QuoridorModele s) {
		this.currentState = s;
	}
	
	public Turn getTurn() {
		System.err.println("getTurn() non implémenté");
		return null;
	}
}
