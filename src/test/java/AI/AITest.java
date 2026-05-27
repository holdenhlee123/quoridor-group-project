package AI;

import static org.junit.Assert.*;

import java.util.Iterator;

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
		Turn t = null;
		try {
			t = ai.getTurn();
		} catch (InterruptedException e) {
			fail("Interrupted (somehow?)");
		}
		assertTrue(modele.validTurn(t));
	}
	
	@Test
	public void testNegamaxFirstTurnValid() {
		AIMoyenne ai = new AIMoyenne();
		ai.loadState(modele);
		ai.setNumPlayer(1);
		Turn t = null;
		try {
			t = ai.getTurn();
		} catch (InterruptedException e) {
			fail("Interrupted (somehow?)");
		}
		assertTrue(modele.validTurn(t));
	}
	
	@Test public void testDifficileValid() {
		AIDifficile ai = new AIDifficile();
		ai.loadState(modele);
		ai.setNumPlayer(1);
		Turn t = null;
		try {
			t = ai.getTurn();
		} catch (InterruptedException e) {
			fail("Interrupted (somehow?)");
		}
		System.out.println(ai.countFocus);
		assertTrue(modele.validTurn(t));
	}
	//(depth 3)
	//No Memo, no alphabeta: 32.411s
	//Memo, no alphabeta: 31.410s
	//No Memo, alphabeta: 2.436s
	//Memo and alphabeta: 2.109s
	
	/*
	//@Test
	public void testNegamaxAlphaBetaSameMove() {
		//This test needs CHOICES to be 1 but in theory they should always return the same move
		QuoridorModele modeleab = null;
		try {
			modeleab = modele.clone();
		} catch (CloneNotSupportedException e) {
			fail("cloning failed");
		}
		AINegamax n = new AINegamax();
		AIMoyenne nab = new AIMoyenne();
		for(int i = 0; i < 20; i++) {
			assertTrue(modele.hash_state() == modeleab.hash_state());
			System.out.println("models are the same");
			
			n.loadState(modele);
			nab.loadState(modeleab);
			n.setNumPlayer(modele.getActivePlayer());
			nab.setNumPlayer(modeleab.getActivePlayer());
			
			Turn nTurn = null;
			try {
				nTurn = n.getTurn();
			} catch (InterruptedException e) {
				fail("Interrupted (somehow?)");
			}
			System.out.println("negamax does " + nTurn);
			Turn nabTurn = null;
			try {
				nabTurn = nab.getTurn();
			} catch (InterruptedException e) {
				fail("Interrupted (somehow?)");
			}
			System.out.println("negamax AB does " + nabTurn);
			assertTrue(nTurn.equals(nabTurn));
			
			modele.playTurn(nTurn);
			modeleab.playTurn(nabTurn);
		}
	}
	
	@Test
	public void testNegamaxCheating() {
		modele.playTurn(new Move(7, 4));
		modele.playTurn(new Move(1, 4));
		modele.playTurn(new Move(6, 4));
		modele.playTurn(new Move(2, 4));
		modele.playTurn(new Move(5, 4));
		modele.playTurn(new Move(3, 4));
		modele.playTurn(new WallPlacement(15, 5));
		modele.playTurn(new WallPlacement(3, 4));
		modele.playTurn(new WallPlacement(15, 3));
		modele.playTurn(new WallPlacement(9, 3));
		modele.playTurn(new WallPlacement(7, 4));
		modele.playTurn(new WallPlacement(10, 4));
		modele.playTurn(new WallPlacement(4, 3));
		modele.playTurn(new Move(3, 5));
		//he said Wall placement: (4, 5) which should be illegal
		boolean valid = modele.validTurn(new WallPlacement(4, 5));
		System.out.println(valid);
		Iterator<Turn> tit = modele.getValidTurns().iterator();
		while(tit.hasNext()) {
			System.out.println(tit.next());
		}
		
		AIMoyenne ai = new AIMoyenne();
		ai.loadState(modele);
		ai.setNumPlayer(1);
		try {
			System.out.println("he said " + ai.getTurn());
		} catch (InterruptedException e) {
			fail("erm interrupted?");
		}
	}
	*/
	
	//Test if cloning takes a ton of time vs just moving back and forth on the same state
}
