package Controller;

import AI.AI;
import Modele.QuoridorModele;
import Structures.*;

public class AICalculator implements Runnable {
	SharedTurn shared;
	QuoridorModele state;
	AI currentAI;

	public AICalculator(SharedTurn s) {
		this.shared = s;
	}

	public void run() {
		while(true) {
			try {
				synchronized (this) {
					wait(); 
					System.out.println("im calcing it!");
					if(this.state == null) {
						System.err.println("State not updated in AICalculator!");
					} else if(this.currentAI == null) {
						System.err.println("AI not set in AICalculator!");
					} else {
						shared.turn = currentAI.getTurn();
						this.state = null;
					}
				}
			} catch (InterruptedException e) {
				// Reset state to null to force it to be updated before the next
				this.state = null;
			}
		}
	}
	
	public synchronized void calculateNextTurn() {
		notify();
	}


	public void update(QuoridorModele s, AI ai) {
		if(s == null) {
			System.err.println("Attempted update with null state in AICalculator");
		}
		this.state = s;
		if(ai == null) {
			System.err.println("Attempted update with null ai in AICalculator");
		}
		this.currentAI = ai;
		currentAI.loadState(state);
	}
}
