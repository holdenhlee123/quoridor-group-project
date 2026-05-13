package AI;

import Modele.QuoridorModele;
import Structures.*;
import java.util.*;

public class AINaiveWalker extends AI{
	
	@Override
	public Turn getTurn() {
		List<Turn> options = currentState.getValidTurns();
		int size = options.size();
		int min = Integer.MAX_VALUE,res=0;
		int Dijkstra[][] = greedyMove(currentState, playerNum);
		for(int i = 0; i < size; i++) {
			if(options.get(i).isWallPlacement()) break;
			if(Dijkstra[options.get(i).getLine()][options.get(i).getColumn()] < min){
				res = i;
				min = Dijkstra[options.get(i).getLine()][options.get(i).getColumn()];
			}
		}
		return options.get(res);
	}

	private int[][] greedyMove(QuoridorModele state, int player) {
		int dim = state.getDimension();
		int Dijkstra[][] = new int[dim][dim];
		int move[][] = {{0,1},{0,-1},{1,0},{-1,0}};
		int temp;
		PriorityQueue<PriorityPosition> pq = new PriorityQueue<>((a, b) -> Integer.compare(a.priority, b.priority));
		Arrays.fill(Dijkstra, Integer.MAX_VALUE);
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
				if(state.validMoveHypothetical(newX, newY,current.l, current.c, player)) {
						continue;
				}
				if (newDist < Dijkstra[newX][newY]) {
					Dijkstra[newX][newY] = newDist;
					pq.add(new PriorityPosition(newX, newY, newDist, 0));
				}
			}
		}
		return Dijkstra;
	}
}
