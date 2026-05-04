package AI;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

import Modele.QuoridorModele;
import Structures.*;

public class AITest {

	QuoridorModele modele;

	@Before
	public void init() {
		modele = new QuoridorModele();
	}

	@Test
	public void testRandomValidity() {
		AI ai = new AIRandom();
		ai.loadState(modele);
		Turn t = ai.getTurn();
		assertTrue(modele.validTurn(t));
	}
	
	@Test
	public void testMinimaxFirstTurn() {
		AI ai = new AIMinimax();
		ai.loadState(modele);
		Turn t = ai.getTurn();
		System.out.println(t);
		assertTrue(modele.validTurn(t));
	}

	@Test
	public void testUniqueStateCode() {
		//test to be written
	}
}
