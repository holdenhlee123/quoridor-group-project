package AI;

import java.util.List;
import java.util.Random;

import Structures.*;

public class AIRandom extends AI{
	Random rand = new Random();
	
	@Override
	public Turn getTurn() {
		List<Turn> options = currentState.getValidTurns();
		int size = options.size();
		int index = rand.nextInt(size);
		return options.get(index);
	}
}
