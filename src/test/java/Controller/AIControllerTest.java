package Controller;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

import Modele.QuoridorModele;

public class AIControllerTest {
	
	QuoridorModele modele;
	AIController control;
	
	@Before
	public void init() {
		modele = new QuoridorModele();
		control = new AIController();
	}
	
	@Test
	public void test() {
		fail("Not yet implemented");
	}

}
