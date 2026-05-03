package AI;

import java.util.LinkedList;
import java.util.Random;

import Structures.*;

public class AIRandom extends AI{
	Random rand;
	
	@Override
	public Turn getTurn() {
		LinkedList<Turn> options = currentState.getValidTurns();
		int size = options.size();
		int index = rand.nextInt(size);
		return options.get(index);
	}
}
