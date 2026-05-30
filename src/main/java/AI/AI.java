package AI;

import java.util.Random;

import Modele.QuoridorModele;
import Structures.*;

public abstract class AI {
	QuoridorModele currentState;
	// exprime l'état actuel du jeu
	protected int playerNum;
	Random rand;
	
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
	
	public void seedRandom(int seed) {
		this.rand = new Random(seed);
	}
}
