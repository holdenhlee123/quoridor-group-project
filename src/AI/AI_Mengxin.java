package AI;

import Modele.QuoridorModele;
import Structures.*;
import java.util.*;

public abstract class AI_Mengxin extends AI{
	int MAX_DEPTH = 3; // profondeur maximale de recherche

	protected int negamax(QuoridorModele state, int depth, int abScore, boolean adversary) {
		int bestScore = abScore;
		if (depth == 0) {
			return Estimator.estimate(state, playerNum)-Estimator.estimate(state, 3 - playerNum); // évaluer la position pour le joueur actuel
		}
		List<Turn> validTurns = state.getValidTurns();
		if(adversary) {
			int score = Integer.MIN_VALUE;
			for (Turn turn : validTurns) {
				state.playTurn(turn);
				score = Math.max(score, negamax(state, depth - 1, bestScore, false));
				bestScore = Math.max(bestScore, score);
				state.undo();
				if (bestScore >= abScore || prune(state, depth, abScore)) {
					break; // coupure alpha-beta
				}
			}
			return score;
		}else{
			int score = Integer.MAX_VALUE;
			for (Turn turn : validTurns) {
				state.playTurn(turn);
				score = Math.min(score, negamax(state, depth - 1, bestScore, true));
				bestScore = Math.min(bestScore, score);
				state.undo();
				if (bestScore <= abScore || prune(state, depth, abScore)) {
					break; // coupure alpha-beta
				}
			}
			return score;
		}
	}
    
	protected boolean prune(QuoridorModele state, int depth, int abScore) {
		System.err.println("prune() non implémenté");
		return false;
	}

	@Override
	public Turn getTurn() {
		List<Turn> validTurns = currentState.getValidTurns();
		Turn bestTurn = null;
		int bestScore = Integer.MAX_VALUE;// le score est le nombre de coups pour gagner, on veut le minimiser
		for (Turn turn : validTurns) {
			currentState.playTurn(turn);
			int temp = negamax(currentState, MAX_DEPTH - 1, bestScore, true);
			if(temp < bestScore) {
				bestScore = temp;
				bestTurn = turn;
			}
			currentState.undo();
		}
		return bestTurn;
	}
}
