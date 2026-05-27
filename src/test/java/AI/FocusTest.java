package AI;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

import Modele.QuoridorModele;

public class FocusTest {

	QuoridorModele modele;

	@Before
	public void init() {
		modele = new QuoridorModele();
	}
	
	@Test
	public void focusTest() {
		modele.getValidTurnsOnPath();
	}
}
