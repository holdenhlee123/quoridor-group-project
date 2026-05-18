package AI;

import Modele.*;
import Structures.*;
import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;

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
			
			//TODO DELETE
			/*
			for(int l = 0; l < dim; l++){
				for(int c = 0; c < dim; c++){
					System.out.printf("%11d", A[l][c]);
				}
				System.out.println();
			}
			System.out.println();
			*/
			
			PriorityPosition current = pq.poll();
			List<Move> m = state.getValidMovesHypothetical(current.l, current.c, player);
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
	
	public static int distToLine(QuoridorModele state, int player) {
		int dim = state.getDimension();

		int goalLine = (player == 1 ? 0 : dim-1);
		int pl = (player == 1 ? state.getLineP1() : state.getLineP2());
		return Math.abs(goalLine - pl);
	}
	
	public static int estimate(QuoridorModele state, int player) {
		// Un haut estimation indique que l'état 'state' est mieux pour le joueur 'player'
		int otherPlayer = ((player == 1) ? 2 : 1);
		return AStar(state, otherPlayer) - AStar(state, player);
	}

	public static int estimateTiebreaker(QuoridorModele state, int player) {
		// Un haut estimation indique que l'état 'state' est mieux pour le joueur 'player'
		int otherPlayer = ((player == 1) ? 2 : 1);
		int aStarDiff = AStar(state, otherPlayer) - AStar(state, player);
		//ajoute de 'tiebreaker' pour prioritiser le minimisation de distance du but
		int distDiff = distToLine(state, otherPlayer) - distToLine(state, player);
		int dim = state.getDimension();
		return (aStarDiff * dim) + distDiff;
		// ça marche car dim est le valeur la plus haut possible pour distDiff
	}

	public static int estimateDijkstra(QuoridorModele state, int player) {
		int[][] d = Dijkstra(state, player);
		if(player == 1){
			return d[state.getLineP1()][state.getColumnP1()];
		}else{
			return d[state.getLineP2()][state.getColumnP2()];
		}
	}
}
