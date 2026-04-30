package AI;

import Structures.*;

public abstract class AI {
	State state;
	//Un objet capable de stocker toute l'information d'un état du jeu
		//(Idealement d'un façon efficace d'acceder et petit en memoire)
	
	public void loadState(State s) {
		this.state = s;
	}
	
	public Move nextMove() {
		System.err.println("nextMove() non implémenté");
		return null;
	}
}
