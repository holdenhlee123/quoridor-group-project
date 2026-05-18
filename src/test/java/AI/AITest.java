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
	public void testNegamaxFirstTurnValid() {
		AINegamaxAlphaBeta ai = new AINegamaxAlphaBeta();
		ai.loadState(modele);
		ai.setNumPlayer(1);
		Turn t = ai.getTurn();
		assertTrue(modele.validTurn(t));
	}

	@Test
	public void testUniqueStateCode() {
		//test to be written
	}
	
	//Test if cloning takes a ton of time vs just moving back and forth on the same state
}
