package AI;

import java.util.*;

import Modele.QuoridorModele;
import Structures.*;


public class AI_Davin extends AI{
	Random rand = new Random();
	private static final int MAX_DEPTH = 4;
	private static final int WIN_SCORE = 1_000_000;

	private HashMap<Integer, Integer> hmap = new HashMap<>();

	private int negamax(QuoridorModele state, int depth, int alpha, int beta, int color) {
		int winner = state.getWinningPlayer();
		if (winner == playerNum) {
			return -color * (WIN_SCORE);
		}
		if (winner == 3 - playerNum) {
			return color * (WIN_SCORE);
		}

		int h_state = state.hash_state();
		if (depth == 0) {
			if (hmap.containsKey(h_state)) {
				return hmap.get(h_state);
			}
			int score = score(state);
			hmap.put(h_state, score);
			return score;
    	}

		List<Turn> validTurns = state.get_AroundValidTurns();
		if (validTurns.isEmpty()) {
			return score(state);
		}

		int bestScore = Integer.MIN_VALUE;
		for (Turn turn : validTurns) {
			state.playTurn(turn);
			int eval = -negamax(state, depth - 1, -beta, -alpha, -color);
			state.undo();

			bestScore = Math.max(bestScore, eval);
			alpha = Math.max(alpha, eval);
			if (alpha >= beta) {
				break;
			}
		}
		return bestScore;
	}

	private int score(QuoridorModele state){
		int myDistance = Estimator.estimateTiebreaker(state, playerNum);
		int opponentDistance = Estimator.estimateTiebreaker(state, 3-playerNum);
		int my_nbWall = state.getActivePlayer() == playerNum ? state.getWallNbP1() : state.getWallNbP2();
		int opp_nbWall = state.getActivePlayer() == playerNum ? state.getWallNbP2() : state.getWallNbP1();
		return 10 * (opponentDistance - myDistance) + 3 * (my_nbWall - opp_nbWall);
	}

	@Override
	public Turn getTurn() {
		if (currentState == null || currentState.getActivePlayer() != playerNum) {
			return null;
		}
		List<Turn> validTurns = currentState.get_AroundValidTurns();

		List<Turn> bestTurns = new ArrayList<>();
		int bestScore = Integer.MIN_VALUE;
		int alpha = Integer.MIN_VALUE;
		int beta = Integer.MAX_VALUE;

		for (Turn turn : validTurns) {
			currentState.playTurn(turn);
			int eval = -negamax(currentState, MAX_DEPTH - 1, -beta, -alpha, 1);
			currentState.undo();

			if (eval >= bestScore) {
				if(eval == bestScore){
					bestTurns.add(turn);
				}else{
					bestTurns.clear();
					bestTurns.add(turn);
					bestScore = eval;
				}
			}
		}

		int index = rand.nextInt(bestTurns.size());
		System.out.println("Player " + playerNum+  " Best turn: " + bestTurns.get(index) + " " + " Score: " + bestScore);
		return bestTurns.get(index);
	}
}
