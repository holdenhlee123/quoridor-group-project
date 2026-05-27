package AI;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import Modele.QuoridorModele;
import Structures.Turn;

public abstract class AIMinmax extends AI{
	int MAX_DEPTH = 3; // profondeur maximale de recherche
	int forgetDepth = 1;

	protected int minmax(QuoridorModele state, int depth, int alpha, int beta, boolean adversary) {
		if (depth == 0||state.getWinningPlayer() > 0) {
			//System.err.println("score: " + score(state));
			return score(state);
		}
		if(adversary) {
			List<Turn> validTurns = getChoices(state, 3 - playerNum);
			//List<Turn> validTurns = state.getValidTurns();
			int score = Integer.MIN_VALUE;
			for (Turn turn : validTurns) {
				/*if(turn.isWallPlacement()&&forget(depth)) {
					continue;
				}*/
				state.playTurn(turn);
				score = Math.max(score, minmax(state, depth-1, alpha, beta, false));
				state.undoSingular();
				alpha = Math.max(alpha, score);
				if (score >= beta || prune(state, depth)) {
					break; // coupure alpha-beta
				}
			}
			return score;
		}else{
			List<Turn> validTurns = getChoices(state, playerNum);
			//List<Turn> validTurns = state.getValidTurns();
			int score = Integer.MAX_VALUE;
			for (Turn turn : validTurns) {
				state.playTurn(turn);
				score = Math.min(score, minmax(state, depth-1, alpha, beta, true));
				state.undoSingular();
				beta = Math.min(beta, score);
				if (score <= alpha || prune(state, depth)) {
					break; // coupure alpha-beta
				}
			}
			return score;
		}
	}

	protected boolean prune(QuoridorModele state, int depth) {
		//System.err.println("prune() non implémenté");
		return false;
	}

	protected int score(QuoridorModele state) {
		return -Estimator.estimate(state, playerNum);
	}

	protected void setDepth(int depth) {
		this.MAX_DEPTH = depth;
	}

	protected boolean forget(int depth){
		return (new Random().nextInt()%depth > (forgetDepth));
	}

	protected List<Turn> getChoices(QuoridorModele state, int player){
		List<Turn> validTurns = new ArrayList<>();
		for(Turn turn : state.getValidMoves()){
			validTurns.add(turn);
		}
		for(Turn turn : Outil.getWallsOnCut(state, player)){
			validTurns.add(turn);
		}
		return validTurns;
	}

	@Override
	public Turn getTurn() {
		List<Turn> validTurns = currentState.getValidTurns();
		List<Turn> bestTurns = new ArrayList<>();
		int bestScore = Integer.MAX_VALUE;// le score est le nombre de coups pour gagner, on veut le minimiser
		for (Turn turn : validTurns) {
			currentState.playTurn(turn);
			int temp = minmax(currentState, MAX_DEPTH-1, Integer.MIN_VALUE, Integer.MAX_VALUE, true);
			if(temp == bestScore) {
				bestTurns.add(turn);
			}else if(temp < bestScore) {
				bestScore = temp;
				bestTurns.clear();
				bestTurns.add(turn);
			}
			//System.out.println("Turn: " + turn.getLine() + " " + turn.getColumn() + " Score: " + temp);
			currentState.undo();
		}
		for(Turn t : bestTurns) {
			System.out.println("Best Turn: " + t.isMove() + " " + t.getLine() + " " + t.getColumn() + " Score: " + bestScore);
		}
		System.out.println();
		//AI should prefer moves
		int validMoveCount = 0;
		int r;
		for(Turn t : bestTurns) {
			if(t.isMove()){
				validMoveCount++;
			}
		}
		if(validMoveCount == 0) {
			r = new Random().nextInt(bestTurns.size());
		}else {
			r = new Random().nextInt(validMoveCount);
		}
		System.out.println("Randomly selected turn index: " + r);
		return bestTurns.get(r);
	}
}
