package AI;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

import Modele.QuoridorModele;
import Structures.Turn;


public class AI_Davin extends AI{
	Random rand = new Random();
	private static final int MAX_DEPTH = 4;
	private static final int WIN_SCORE = 1_000_000;

	private HashMap<Integer, Integer> hmap = new HashMap<>();

	private int negamax(QuoridorModele state, int depth, int alpha, int beta, int color) {
		int winner = state.getWinningPlayer();
		if (winner == playerNum) {
			return color * WIN_SCORE;
		}
		if (winner == 3 - playerNum) {
			return -color * WIN_SCORE;
		}

		int h_state = state.hash_state();
		if (depth == 0) {
			if (hmap.containsKey(h_state)) {
				return color * hmap.get(h_state);
			}
			int score = score(state);
			hmap.put(h_state, score);
			return color * score;
    	}

		List<Turn> validTurns = state.getValidTurns();
		if (validTurns.isEmpty()) {
			return color * score(state);
		}

		int bestScore = Integer.MIN_VALUE;
		for (Turn turn : validTurns) {
			state.playTurn(turn);
			int eval = -negamax(state, depth - 1, -beta, -alpha, -color);
			state.undoSingular();

			bestScore = Math.max(bestScore, eval);
			alpha = Math.max(alpha, eval);
			if (alpha >= beta) {
				break;
			}
		}
		return bestScore;
	}

	// private int score(QuoridorModele state){
	// 	// int position_score = Estimator.estimateTiebreaker(state, playerNum);
	// 	int myDistance = Estimator.estimateAstar(state, playerNum);
	// 	int opponentDistance = Estimator.estimateAstar(state, 3-playerNum);
	// 	int my_nbWall = 1 == playerNum ? state.getWallNbP1() : state.getWallNbP2();
	// 	int opp_nbWall = 1 == playerNum ? state.getWallNbP2() : state.getWallNbP1();
	// 	// return 15 * (position_score) + 4 * (my_nbWall - opp_nbWall);
	// 	return 	5 * (opponentDistance - myDistance) + 1 * (my_nbWall - opp_nbWall)
	// 		 	- (20 * myDistance);
	// }

	private int score(QuoridorModele state){
		int myDistance = Estimator.estimateAstar(state, playerNum);
		int opponentDistance = Estimator.estimateAstar(state, 3 - playerNum);

		int myWalls = playerNum == 1 ? state.getWallNbP1() : state.getWallNbP2();
		int oppWalls = playerNum == 1 ? state.getWallNbP2() : state.getWallNbP1();

		int score = 0;

		score += 20 * opponentDistance;
		score -= 25 * myDistance;

		score += 3 * (myWalls - oppWalls);

		if (myDistance == 1) {
			score += 10000;
		}
		if (opponentDistance == 1) {
			score -= 10000;
		}

		return score;
	}


	@Override
	public Turn getTurn() {
		if (currentState == null || currentState.getActivePlayer() != playerNum) {
			return null;
		}
		List<Turn> validTurns = currentState.getValidTurns();

		List<Turn> bestTurns = new ArrayList<>();
		int bestScore = Integer.MIN_VALUE;
		int alpha = Integer.MIN_VALUE;
		int beta = Integer.MAX_VALUE;

		for (Turn turn : validTurns) {
			currentState.playTurn(turn);
			int eval = -negamax(currentState, MAX_DEPTH - 1, -beta, -alpha, -1);
			currentState.undoSingular();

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
		for(int i=0 ; i < bestTurns.size() ; i++){
			System.out.println("Player " + playerNum+  " Best turn: " + bestTurns.get(i) + " " + " Score: " + bestScore);
		}
		int index = rand.nextInt(bestTurns.size());
		// System.out.println("Player " + playerNum+  " Best turn: " + bestTurns.get(index) + " " + " Score: " + bestScore);
		return bestTurns.get(index);
	}
}
