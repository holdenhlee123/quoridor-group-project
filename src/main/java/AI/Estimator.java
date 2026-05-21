package AI;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;

import Modele.QuoridorModele;
import Structures.Move;
import Structures.PriorityPosition;

public class Estimator{

	protected static int[][] Dijkstra(QuoridorModele state, int player) {
		int dim = state.getDimension();
		int Dijkstra[][] = new int[dim][dim];
		int temp;
		PriorityQueue<PriorityPosition> pq = new PriorityQueue<>((a, b) -> Integer.compare(a.priority, b.priority));
		for(int l = 0; l < dim; l++){
			Arrays.fill(Dijkstra[l], Integer.MAX_VALUE);
		}
		temp=(player == 1 ? 0 : dim-1);
		for (int i = 0; i < dim; i++) {
			Dijkstra[temp][i] = 0;
		}
		for (int i = 0; i < dim; i++) {
			pq.add(new PriorityPosition(temp, i, 0, 0));
		}
		while (!pq.isEmpty()) {
			PriorityPosition current = pq.poll();
			if (current.priority > Dijkstra[current.l][current.c]) {
				continue;
			}
			int newDist = current.priority + 1;
			List<Move> validMoves = state.getValidMovesHypothetical(current.l, current.c, player);
			for (Move m : validMoves) {
				if (newDist < Dijkstra[m.getLine()][m.getColumn()]) {
					Dijkstra[m.getLine()][m.getColumn()] = newDist;
					pq.add(new PriorityPosition(m.getLine(), m.getColumn(), newDist, 0));
				}
			}
		}
		return Dijkstra;
	}

	protected static int AStar(QuoridorModele state, int player) {
		int dim = state.getDimension();
		int goalLine;
		PriorityQueue<PriorityPosition> pq = new PriorityQueue<>();

		int A[][] = new int[dim][dim];
		for(int l = 0; l < dim; l++){
			Arrays.fill(A[l], Integer.MAX_VALUE);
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
					if(heuristic == 0) {
						return newDist;
					}
					pq.add(new PriorityPosition(l, c, newDist, heuristic));
				}
			}
		}
		return Integer.MAX_VALUE; //pas de chemin trouvé
	}

	//A*, mais on ignore l'autre jouer (il y a un cas possible)
	private static int lonelyAStar(QuoridorModele state, int player) {
		int dim = state.getDimension();
		int goalLine;
		PriorityQueue<PriorityPosition> pq = new PriorityQueue<>();

		int A[][] = new int[dim][dim];
		for(int l = 0; l < dim; l++){
			Arrays.fill(A[l], Integer.MAX_VALUE);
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
					if(heuristic == 0) {
						return newDist;
					}
					pq.add(new PriorityPosition(l, c, newDist, heuristic));
				}
			}
		}
		return Integer.MAX_VALUE; //pas de chemin trouvé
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

	public static int distToLine(QuoridorModele state, int player) {
		int dim = state.getDimension();
		int goalLine = (player == 1 ? 0 : dim-1);
		int pl = (player == 1 ? state.getLineP1() : state.getLineP2());
		return Math.abs(goalLine - pl);
	}

	public static int estimate(QuoridorModele state, int player) {
		// Un haut estimation indique que l'état 'state' est mieux pour le joueur 'player'
		
		int otherPlayer = ((player == 1) ? 2 : 1);
		
		// on ajoute un numéro très haut (ou bas) pour les jeux qui sont fini
		// (mais parmi les jeux comme ça, il faut quand même préferer les chemins les plus courts, juste au cas où)
		int gameOverModifier = 0;
		
		int winner = state.getWinningPlayer();
		if(winner == player) {
			gameOverModifier = 100000;
		}
		else if(winner == otherPlayer) {
			gameOverModifier = -100000;
		}
		
		int otherDist = AStar(state, otherPlayer);
		int thisDist = AStar(state, player);
		
		// Si l'un ou l'autre trouve pas de chemin, il essayer encore en ignorant l'autre jouer.
		if (otherDist == Integer.MAX_VALUE)
			otherDist = lonelyAStar(state, otherPlayer);
		if (thisDist == Integer.MAX_VALUE)
			thisDist = lonelyAStar(state, player);
		
		return (otherDist - thisDist) + gameOverModifier;
	}

	public static int estimateTiebreaker(QuoridorModele state, int player) {
		//on reprend estimate pour la partie la plus grande de l'estimation
		int aStarDiff = estimate(state, player);
		
		//ajoute de 'tiebreaker' pour prioritiser le minimisation de distance du but
		int otherPlayer = ((player == 1) ? 2 : 1);
		int distDiff = distToLine(state, otherPlayer) - distToLine(state, player);
		int dim = state.getDimension();
		return (aStarDiff * dim) + distDiff;
		
		// ça marche car dim est le valeur la plus haut possible pour distDiff
	}
	
	//TODO add a bonus for having more walls than the opponent

	public static int estimateAstar(QuoridorModele state, int player) {
		int[][] d = Dijkstra(state, player);
		if(player == 1){
			return d[state.getLineP1()][state.getColumnP1()];
		}else{
			return d[state.getLineP2()][state.getColumnP2()];
		}
		// return AStar(state, player);
	}

	public static int estimateDijkstra(QuoridorModele state, int player) {
		int v1,v2;
		int[][] d = Dijkstra(state, player);
		if(player == 1){
			v1 = d[state.getLineP1()][state.getColumnP1()];
			d = Dijkstra(state, 3-player);
			v2 = d[state.getLineP2()][state.getColumnP2()];
			return v1-v2;
		}else{
			v1 = d[state.getLineP2()][state.getColumnP2()];
			d = Dijkstra(state, 3-player);
			v2 = d[state.getLineP1()][state.getColumnP1()];
			return v1-v2;
		}
	}
}
