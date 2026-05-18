package AI;

import Structures.*;
import java.util.*;

public class AINaiveWalker extends AI{

	@Override
	public Turn getTurn() {
		List<Turn> options = currentState.getValidTurns();
		int size = options.size();
		int min = Integer.MAX_VALUE,res=0;
		int Dijkstra[][] = Estimator.Dijkstra(currentState, playerNum);
		// System.out.println("Player " + playerNum);
		// for (int i = 0; i < Dijkstra.length; i++) {
		// 	System.out.println(Arrays.toString(Dijkstra[i]));
		// }
		for(int i = 0; i < size; i++) {
			if(options.get(i).isWallPlacement()) break;
			if(Dijkstra[options.get(i).getLine()][options.get(i).getColumn()] < min){
				res = i;
				min = Dijkstra[options.get(i).getLine()][options.get(i).getColumn()];
			}
		}
		return options.get(res);
	}
}
