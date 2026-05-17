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
//		System.out.println(a);
		assertTrue(a == 8);
	}
	
	@Test
	public void repeatedAStarTest() {
		//To be written. is it really faster?
	}
	
	@Test 
	public void  estimateInitialStateTest() {
		int player = state.getActivePlayer();
		int e = Estimator.estimateTiebreaker(state, player);
//		System.out.println(e);
		assertTrue(e == 0);
		int e2 = Estimator.estimateTiebreaker(state, 2);
		assertTrue(e2 == 0);
	}
	
	@Test 
	public void  estimateStateP1MoveTest() {
		state.playTurn(new Move(7, 4));
		int e = Estimator.estimateTiebreaker(state, 1);
//		printBoardState(state);
		int a = Estimator.AStar(state, 1);
		assertTrue(a == 7);
		int b = Estimator.AStar(state, 2);
		assertTrue(b == 7);
		assertTrue(e == 0);
		int e2 = Estimator.estimateTiebreaker(state, 2);
		assertTrue(e2 == 0);
	}
	
	@Test 
	public void  estimateEqualWallTest() {
		state.playTurn(new WallPlacement(7, 4));
		int e = Estimator.estimateTiebreaker(state, 1);
//		printBoardState(state);
		int a = Estimator.AStar(state, 1);
		assertTrue(a == 9);
		int b = Estimator.AStar(state, 2);
		assertTrue(b == 9);
		assertTrue(e == 0);
		int e2 = Estimator.estimateTiebreaker(state, 2);
		assertTrue(e2 == 0);
	}
	
	@Test 
	public void  estimateUnequalWallTest() {
		state.playTurn(new Move(8, 5)); //p1
		state.playTurn(new WallPlacement(15, 5)); //p2
		int e1 = Estimator.estimateTiebreaker(state, 1);
		printBoardState(state);
		int a = Estimator.AStar(state, 1);
		assertTrue(a == 9);
		int b = Estimator.AStar(state, 2);
		assertTrue(b == 8);
		assertTrue(e1 == -1);
		int e2 = Estimator.estimateTiebreaker(state, 2);
		assertTrue(e2 == 1);
	}
	
	public static void printBoardState(QuoridorModele state) {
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
