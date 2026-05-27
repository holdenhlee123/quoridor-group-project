package AI;

import static org.junit.Assert.*;

import java.util.Iterator;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

import Modele.QuoridorModele;
import Structures.Move;

public class PathfinderTest {

	private QuoridorModele modele;
	
	@Before
	public void init() {
		modele = new QuoridorModele();
	}

	@Test 
	public void testTracePath() {
		
	}
	
	@Test 
	public void testAStar() {
		List<Move> moves = Pathfinder.AStar(modele, 1);
		if(moves == null) fail("uh oh its null");
		Iterator<Move> it = moves.iterator();
		while(it.hasNext()) {
			System.out.println(it.next());
		}
	}
	
	@Test
	public void testPathTermination() {
		Pathfinder.getPath(modele, 1);
	}
}
