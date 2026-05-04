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
		PriorityQueue<Position> pq = new PriorityQueue<>((a, b) -> Integer.compare(a.distance, b.distance));
		for(int l = 0; l < dim; l++){
			Arrays.fill(Dijkstra[l], Integer.MAX_VALUE);
		}
		temp=(player == 1 ? 0 : dim-1);
		for (int i = 0; i < dim; i++) {
			Dijkstra[temp][i] = 0;
		}
		for (int i = 0; i < dim; i++) {
			pq.add(new Position(0, i, 0));
		}
		while (!pq.isEmpty()) {
			Position current = pq.poll();
			if (current.distance > Dijkstra[current.x][current.y]) {
				continue;
			}
			for (int[] m : move) {
				int newX = current.x + m[0];
				int newY = current.y + m[1];
				int newDist = current.distance + 1;
				if(modele.validMoveHypothetical(newX, newY,current.x, current.y, player)) {
					if (newDist < Dijkstra[newX][newY]) {
						Dijkstra[newX][newY] = newDist;
						pq.add(new Position(newX, newY, newDist));
					}
						continue;
				}
				if (newDist < Dijkstra[newX][newY]) {
					Dijkstra[newX][newY] = newDist;
					pq.add(new Position(newX, newY, newDist));
				}
			}
		}
		if(player == 1) {
			return Dijkstra[modele.getLineP1()][modele.getColumnP1()];
		}else{
			return Dijkstra[modele.getLineP2()][modele.getColumnP2()];
		}
	}

	public static int estimate(QuoridorModele state, int player) {
		// Un haut estimation indique que l'état 'state' est mieux pour le joueur 'player'
		if(player == 1) return -Dijkstra(state);
		else return Dijkstra(state);
	}
}
