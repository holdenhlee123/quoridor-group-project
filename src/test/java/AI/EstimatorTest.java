package AI;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

import Modele.QuoridorModele;
import Structures.Move;
import Structures.WallPlacement;

public class EstimatorTest {
	
	QuoridorModele state;
	
	@Before
	public void init() {
		state = new QuoridorModele();
	}
	
	@Test
	public void dijkstraTest() {
		int player = state.getActivePlayer();
		int[][] d = Estimator.Dijkstra(state, player);
		int pl;
		int pc;
		if(player == 1) {
			pl = state.getLineP1();
			pc = state.getColumnP1();
		} else {
			pl = state.getLineP2();
			pc = state.getColumnP2();
		}
		assertTrue(d[pl][pc] == 8);
	}
	
	@Test
	public void aStarTest() {
		int player = state.getActivePlayer();
		int a = Estimator.AStar(state, player);
		System.out.println(a);
		assertTrue(a == 8);
	}
	
	@Test 
	public void  estimateInitialStateTest() {
		int player = state.getActivePlayer();
		int e = Estimator.estimate(state, player);
		System.out.println(e);
		assertTrue(e == 0);
	}
	
	@Test 
	public void  estimateStateP1MoveTest() {
		state.playTurn(new Move(7, 4));
		int e = Estimator.estimate(state, 1);
		printBoardState(state);
		int a = Estimator.AStar(state, 1);
		assertTrue(a == 7);
		int b = Estimator.AStar(state, 1);
		assertTrue(b == 7);
		assertTrue(e == 0);
	}
	
	@Test 
	public void  estimateStateWallTest() {
		state.playTurn(new Move(7, 4));
		int e = Estimator.estimate(state, 1);
		printBoardState(state);
		int a = Estimator.AStar(state, 1);
		assertTrue(a == 7);
		int b = Estimator.AStar(state, 1);
		assertTrue(b == 7);
		assertTrue(e == 0);
		state.playTurn(new WallPlacement(14, 4));
		e = Estimator.estimate(state, 2);
		printBoardState(state);
		a = Estimator.AStar(state, 2);
		assertTrue(a == 7);
		b = Estimator.AStar(state, 2);
		assertTrue(b == 7);
		assertTrue(e == 0);
	}
	
	public void printBoardState(QuoridorModele state) {
	    int[][] murs = state.getWalls();
		for (int i = 0; i < state.getDimension(); i++) {
	        // row of squares
	        for (int j = 0; j < state.getDimension(); j++) {
	          if (i == state.getLineP1() && j == state.getColumnP1())
	            System.out.print("P1 ");
	          else if (i == state.getLineP2() && j == state.getColumnP2())
	            System.out.print("P2 ");
	          else
	            System.out.print("   ");

	          // vertical wall between (i,j) and (i,j+1)
	          if (j < state.getDimension() - 1) {
	            if (murs[2 * i][j] == 1)
	              System.out.print("1");
	            else if (murs[2 * i][j] == 2)
	              System.out.print("2");
	            else
	              System.out.print("|");
	          }
	        }
	        System.out.println();

	        // row of horizontal walls between row i and i+1
	        if (i < state.getDimension() - 1) {
	          for (int j = 0; j < state.getDimension(); j++) {
	            if (murs[2 * i + 1][j] == 1)
	              System.out.print("=1=");
	            else if (murs[2 * i + 1][j] == 2)
	              System.out.print("=2=");
	            else
	              System.out.print("---");

	            // intersection between columns
	            if (j < state.getDimension() - 1)
	              System.out.print("+");
	          }
	          System.out.println();
	        }
	      }
	}
}
