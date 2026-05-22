package Controller;

import javax.swing.Timer;

import AI.AI;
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

	private SharedTurn shared;

	private QuoridorModele modele;

	private AICalculator calc;
	private Thread calcThread;

	public AIController(Game g) {
		this.game = g;
		tickCounter = 0;
		shared = new SharedTurn(); //null by default
		turnTimer = new Timer(16, ev -> {
			tick();
		});
		calc = new AICalculator(shared);
		calcThread = new Thread(calc);
		calcThread.setDaemon(true); //some light demonic possession
		calcThread.start();

		turnRequested = false;
	}

	public void update() {

	}

	public void requestTurnIfNecessary(QuoridorModele m, AI ai) {
		System.out.println("we boutta request");
		if(ai != null) {
			if(!turnRequested) {
				requestAITurn(m, ai);
			} else if(!turnTimer.isRunning()) {
				//continue if paused
				turnTimer.start();
			}
		}
	}

	//player turns should be blocked until turnrequested is false
	//what if the game gets paused? or undo/redo? 
	//I would say, in all those cases, just interrupt (throw away) the request,
	//and then maybe recall the startup function?
	//maybe the timer should be paused on pause, and then restart on continue. but undo/redo should definitely interrupt.

	private void tick() {
		if(tickCounter < aiTurnSpeed)
			tickCounter++;
		else {
			//check if received
			Turn t = shared.turn;
			if(t != null) {
				turnRequested = false;
				turnTimer.stop();
				game.playAITurn(t);
			}
		}
	}

	private void requestAITurn(QuoridorModele m, AI currentAI) {
		System.out.println("I'm request");
		modele = m;
		if(turnRequested) {
			interruptCalculator();
		}
		calc.update(this.modele, currentAI);
		tickCounter = 0;
		turnTimer.start();
		turnRequested = true;
		calc.calculateNextTurn();
	}
	/*
	private void hintTick() {
		if(tickCounter < aiTurnSpeed)
			tickCounter++;
		else {
			//check if received
			if(shared.turn != null) {
				turnTimer.stop();
				modele.playTurn(shared.turn);
			}
		}
	}

	private void requestHint() {
		//with the separate hint timer, get a hint and then send it 
	}
	 */

	// for pause
	public void pauseTurnTimer() {
		if(turnTimer.isRunning()) {
			turnTimer.stop();
		}
	}

	// for undo/redo
	public void interruptCalculator() {
		calcThread.interrupt();
		turnRequested = false;
	}
}
