package AI;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;

import Modele.QuoridorModele;
import Structures.Move;
import Structures.PriorityPosition;

public class Pathfinder {
	public static List<Move> getPath(QuoridorModele state, int player) {
		List<Move> path = AStar(state, player);
		if(path == null) path = lonelyAStar(state, player);
		return path;
	}
	
	public static List<Move> tracePath(int[][][] routing, int[] end, int[] start){
		List<Move> path = new LinkedList<>();
		int[] current = end;
		while(current[0] != start[0] || current[1] != start[1]) {
			if(current[0] == -1 || current[1] == -1) return null;
			path.addFirst(new Move(current[0], current[1]));
			current = routing[current[0]][current[1]];
		}
		return path;
	}
	
	public static List<Move> AStar(QuoridorModele state, int player) {
		int dim = state.getDimension();
		int goalLine;
		PriorityQueue<PriorityPosition> pq = new PriorityQueue<>();

		int A[][] = new int[dim][dim];
		for(int l = 0; l < dim; l++){
			Arrays.fill(A[l], Integer.MAX_VALUE);
		}
		
		int[][][] routing = new int[dim][dim][2];
		for(int l = 0; l < dim; l++){
			for(int c = 0; c < dim; c++) {
				Arrays.fill(routing[l][c], -1);
			}
		}

		goalLine = (player == 1 ? 0 : dim-1);

		int pl = (player == 1 ? state.getLineP1() : state.getLineP2());
		int pc = (player == 1 ? state.getColumnP1() : state.getColumnP2());
		A[pl][pc] = 0;
		pq.add(new PriorityPosition(pl, pc, 0, 0));
		while (!pq.isEmpty()) {

			PriorityPosition current = pq.poll();
			for (Move move : state.getValidMovesHypothetical(current.l, current.c, player)) {
				int newDist = current.distance + 1;
				int heuristic = Math.abs(goalLine - move.getLine());
				int l = move.getLine();
				int c = move.getColumn();
				if (newDist < A[l][c]) {
					A[l][c] = newDist;
					routing[l][c] = new int[]{current.l, current.c};
					if(heuristic == 0) {
						return tracePath(routing, new int[]{l, c}, new int[]{pl, pc});
					}
					pq.add(new PriorityPosition(l, c, newDist, heuristic));
				}
			}
		}
		return null; //pas de chemin trouvé
	}

	//A*, mais on ignore l'autre jouer (il y a un cas possible)
	public static List<Move> lonelyAStar(QuoridorModele state, int player) {
		int dim = state.getDimension();
		int goalLine;
		PriorityQueue<PriorityPosition> pq = new PriorityQueue<>();

		int A[][] = new int[dim][dim];
		for(int l = 0; l < dim; l++){
			Arrays.fill(A[l], Integer.MAX_VALUE);
		}

		int[][][] routing = new int[dim][dim][2];
		for(int l = 0; l < dim; l++){
			for(int c = 0; c < dim; c++) {
				Arrays.fill(routing[l][c], -1);
			}
		}
	
		goalLine = (player == 1 ? 0 : dim-1);

		int pl = (player == 1 ? state.getLineP1() : state.getLineP2());
		int pc = (player == 1 ? state.getColumnP1() : state.getColumnP2());
		A[pl][pc] = 0;
		pq.add(new PriorityPosition(pl, pc, 0, 0));
		while (!pq.isEmpty()) {

			PriorityPosition current = pq.poll();
			for (Move move : getValidMovesHypotheticalIgnoring(state, current.l, current.c)) {
				int newDist = current.distance + 1;
				int heuristic = Math.abs(goalLine - move.getLine());
				int l = move.getLine();
				int c = move.getColumn();
				if (newDist < A[l][c]) {
					A[l][c] = newDist;
					routing[l][c] = new int[]{current.l, current.c};
					if(heuristic == 0) {
						return tracePath(routing, new int[]{l, c}, new int[]{pl, pc});
					}
					pq.add(new PriorityPosition(l, c, newDist, heuristic));
				}
			}
		}
		return null; //pas de chemin trouvé
		// Il y a un problème avec le modèle si jamais il trouve pas de chemin
	}

	//Pour lonelyAStar. Car ça ignore un peu des regles il est pas dans le modèle
	private static List<Move> getValidMovesHypotheticalIgnoring(QuoridorModele state, int ligneDep, int colonneDep) {
		List<Move> validMoves = new ArrayList<>();

		int dim = state.getDimension();

		int[][] tableMur = state.getWalls();

		int[][] dirsPion = { { 0, 1 }, { 0, -1 }, { 1, 0 }, { -1, 0 } };
		for(int[] dir : dirsPion) {
			int dL = dir[0];
			int dC = dir[1];

			int ligneDes = ligneDep + dL;
			int colonneDes = colonneDep + dC;

			// Bounds check
			if (ligneDes < 0 || colonneDes < 0 || ligneDes >= dim || colonneDes >= dim)
				continue;

			// Walls check
			// RIGHT
			if (dL == 0 && dC == 1)
				if(tableMur[2 * ligneDep][colonneDep] == 0)
					validMoves.add(new Move(ligneDes, colonneDes));

			// LEFT
			if (dL == 0 && dC == -1)
				if(tableMur[2 * ligneDep][colonneDep - 1] == 0)
					validMoves.add(new Move(ligneDes, colonneDes));

			// DOWN
			if (dL == 1 && dC == 0)
				if(tableMur[2 * ligneDep + 1][colonneDep] == 0)
					validMoves.add(new Move(ligneDes, colonneDes));

			// UP
			if (dL == -1 && dC == 0)
				if(tableMur[2 * ligneDep - 1][colonneDep] == 0)
					validMoves.add(new Move(ligneDes, colonneDes));
		}
		return validMoves;
	}
}
