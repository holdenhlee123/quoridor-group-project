package Controller;

import javax.swing.Timer;

import AI.*;
import Modele.QuoridorModele;
import Structures.*;
import View.Game;

public class AIController {
	private final Game game;
	
	private int aiTurnSpeed = 30; //ticks, 60 ticks/second
	private int tickCounter;

	private Timer turnTimer;
	private Timer hintTimer;

	private boolean turnRequested;
	private boolean interrupting;
	
	private SharedTurn shared;

	private AICalculator calc;
	private Thread calcThread;
	
	private AI hintAI = new AIFacile();

	public AIController(Game g) {
		this.game = g;
		tickCounter = 0;
		shared = new SharedTurn(); //null by default

		turnTimer = new Timer(16, ev -> { tick(); });
		hintTimer = new Timer(16, ev -> { hintTick(); });

		calc = new AICalculator(shared, this);
		calcThread = new Thread(calc);
		calcThread.setDaemon(true); //some light demonic possession
		calcThread.start();

		turnRequested = false;
		interrupting = false;
	}

	public void update() {

	}

	public void requestTurnIfNecessary(QuoridorModele modele, AI ai) {
		if(ai != null) {
			if(!turnRequested) {
				requestAITurn(modele, ai);
			} else if(!turnTimer.isRunning()) {
				//continue if paused
				turnTimer.start();
			}
		}
	}
	
	private void requestAITurn(QuoridorModele modele, AI currentAI) {
		if(turnRequested) {
			interruptCalculator();
		}
		calc.update(modele, currentAI);
		tickCounter = 0;
		turnTimer.start();
		turnRequested = true;
		calc.calculateNextTurn();
	}
	
	private void tick() {
		if(tickCounter < aiTurnSpeed) {
			tickCounter++;
		} else {
			//check if received
			Turn t = shared.turn;
			if(t != null) {
				shared.turn = null;
				tickCounter = 0;
				turnTimer.stop();
				turnRequested = false;
				game.playAITurn(t);
			}
		}
	}
	
	public void requestHint(QuoridorModele modele) {
		if(turnRequested) {
			interruptCalculator();
		}
		hintAI.setNumPlayer(modele.getActivePlayer());
		calc.update(modele, hintAI);
		hintTimer.start();
		turnRequested = true;
		calc.calculateNextTurn();
	}
	
	private void hintTick() {
		//check if received
		Turn t = shared.turn;
		if(t != null) {
			shared.turn = null;
			hintTimer.stop();
			turnRequested = false;
			game.showHint(t);
		}
	}

	// for pause
	public void pauseTurnTimer() {
		if(turnTimer.isRunning()) {
			turnTimer.stop();
		}
	}

	// for undo/redo
	public void interruptCalculator() {
		if(turnRequested) {
			interrupting = true;
			calcThread.interrupt();
			while(interrupting) {//should be a very short wait, just meant to synchronize threads
				try {
					Thread.sleep(1);
				} catch (InterruptedException e) {
					System.err.println("interrupted??");
				} 
			}
			shared.turn = null;
			tickCounter = 0;
			turnTimer.stop();
			turnRequested = false;
		}
	}
	
	public void finishInterrupt() {
		interrupting = false;
	}
}
