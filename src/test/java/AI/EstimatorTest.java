package AI;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

import Modele.QuoridorModele;

public class EstimatorTest {
	
	QuoridorModele modele;
	
	@Before
	public void init() {
		modele = new QuoridorModele();
	}
	
	@Test
	public void dijkstraTest() {
		int d = Estimator.Dijkstra(modele);
		assertTrue(d == 8);
	}
	
	@Test
	public void aStarTest() {
		int a = Estimator.AStar(modele);
		System.out.println(a);
		assertTrue(a == 8);
	}
}
