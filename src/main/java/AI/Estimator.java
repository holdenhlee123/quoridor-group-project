package AI;

import Modele.*;
import Structures.*;
import java.util.Arrays;
import java.util.PriorityQueue;

public class Estimator{

	protected static int Dijkstra(QuoridorModele modele) {
		int dim = modele.getDimension();
		int Dijkstra[][] = new int[dim][dim];
		int move[][] = {{0,1},{0,-1},{1,0},{-1,0}};
		int player = modele.getActivePlayer();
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
			pq.add(new PriorityPosition(0, i, 0, 0));
		}
		while (!pq.isEmpty()) {
			PriorityPosition current = pq.poll();
			if (current.priority > Dijkstra[current.l][current.c]) {
				continue;
			}
			for (int[] m : move) {
				int newX = current.l + m[0];
				int newY = current.c + m[1];
				int newDist = current.priority + 1;
				if(modele.validMoveHypothetical(newX, newY,current.l, current.c, player)) {
					if (newDist < Dijkstra[newX][newY]) {
						Dijkstra[newX][newY] = newDist;
						pq.add(new PriorityPosition(newX, newY, newDist, 0));
					}
				}
			}
		}
		if(player == 1) {
			return Dijkstra[modele.getLineP1()][modele.getColumnP1()];
		}else{
			return Dijkstra[modele.getLineP2()][modele.getColumnP2()];
		}
	}
	
	
	//a robust getValidMovesHypothetical would be much better. 
	//given a hypothetical position, gives the list of valid moves that 
	//the player could do (including if the player is next to the opponent)
	
	protected static int AStar(QuoridorModele modele) {
		int dim = modele.getDimension();
		int move[][] = {{0,1},{0,-1},{1,0},{-1,0}};
		int player = modele.getActivePlayer();
		int goalLine;
		PriorityQueue<PriorityPosition> pq = new PriorityQueue<>();
		
		int A[][] = new int[dim][dim];
		for(int l = 0; l < dim; l++){
			Arrays.fill(A[l], Integer.MAX_VALUE);
		}
		
		goalLine = (player == 1 ? 0 : dim-1);
		
		int pl;
		int pc;
		if(player == 1) {
			pl = modele.getLineP1();
			pc = modele.getColumnP1();
		} else {
			pl = modele.getLineP2();
			pc = modele.getColumnP2();
		}
		A[pl][pc] = 0;
		pq.add(new PriorityPosition(pl, pc, 0, 0));
		while (!pq.isEmpty()) {
			PriorityPosition current = pq.poll();
			for (int[] m : move) {
				int newL = current.l + m[0];
				int newC = current.c + m[1];
				int newDist = current.distance + 1;
				int heuristic = Math.abs(goalLine - newL);
				if(modele.validMoveHypothetical(newL, newC, current.l, current.c, player)) {
					if (newDist < A[newL][newC]) {
						A[newL][newC] = newDist;
						if(heuristic == 0) {
							return newDist;
						}
						pq.add(new PriorityPosition(newL, newC, newDist, heuristic));
					}
				}
			}
		}
		return Integer.MAX_VALUE; //pas de chemin trouvé
	}

	public static int estimate(QuoridorModele state, int player) {
		// Un haut estimation indique que l'état 'state' est mieux pour le joueur 'player'
		if(player == 1) return -Dijkstra(state);
		else return Dijkstra(state);
	}
}
