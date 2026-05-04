package AI;

import Structures.*;
import java.util.*;

public class AINaiveWalker extends AI{
	
	@Override
	public Turn getTurn() {
		List<Turn> options = currentState.getValidTurns();
		int size = options.size();
		int min = Integer.MAX_VALUE,res=0;
		for(int i = 0; i < size; i++) {
			if(Estimator.estimate(currentState, playerNum) < min){
				res = i;
				min = Estimator.estimate(currentState, playerNum);
			}
		}
		return options.get(res);
	}
}
