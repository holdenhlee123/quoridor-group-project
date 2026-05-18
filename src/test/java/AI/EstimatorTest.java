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
		int e = Estimator.estimate(state, 1);
//		printBoardState(state);
		int a = Estimator.AStar(state, 1);
		assertTrue(a == 7);
		int b = Estimator.AStar(state, 2);
		assertTrue(b == 7);
		assertTrue(e == 0);
		int e2 = Estimator.estimate(state, 2);
		assertTrue(e2 == 0);
	}
	
	@Test 
	public void  estimateEqualWallTest() {
		state.playTurn(new WallPlacement(7, 4));
		int e = Estimator.estimate(state, 1);
//		printBoardState(state);
		int a = Estimator.AStar(state, 1);
		assertTrue(a == 9);
		int b = Estimator.AStar(state, 2);
		assertTrue(b == 9);
		assertTrue(e == 0);
		int e2 = Estimator.estimate(state, 2);
		assertTrue(e2 == 0);
	}
	
	@Test 
	public void  estimateUnequalWallTest() {
		state.playTurn(new Move(8, 5)); //p1
		state.playTurn(new WallPlacement(15, 5)); //p2
		int e1 = Estimator.estimate(state, 1);
		int a = Estimator.AStar(state, 1);
		assertTrue(a == 9);
		int b = Estimator.AStar(state, 2);
		assertTrue(b == 8);
		assertTrue(e1 == -1);
		int e2 = Estimator.estimate(state, 2);
		assertTrue(e2 == 1);
	}
	
	@Test
	public void complexAStarTest() {
		//Sequence taken from a negamax vs negamax game where AStar failed.
		state.playTurn(new Move(7, 4));
		state.playTurn(new Move(1, 4));
		state.playTurn(new Move(6, 4));
		state.playTurn(new Move(2, 4));
		state.playTurn(new Move(5, 4));
		state.playTurn(new Move(3, 4));
		state.playTurn(new WallPlacement(15, 3));
		state.playTurn(new WallPlacement(9, 3));
		state.playTurn(new WallPlacement(15, 5));
		state.playTurn(new Move(4, 4));
		state.playTurn(new WallPlacement(13, 2));
		state.playTurn(new WallPlacement(14, 7));
		state.playTurn(new WallPlacement(15, 0));
		state.playTurn(new WallPlacement(9, 5));
		state.playTurn(new WallPlacement(13, 6));
		state.playTurn(new WallPlacement(10, 2));
		state.playTurn(new WallPlacement(13, 4));
		state.playTurn(new WallPlacement(8, 6));
		state.playTurn(new WallPlacement(13, 0));
		state.playTurn(new WallPlacement(5, 7));
		state.playTurn(new WallPlacement(6, 4));
		state.playTurn(new WallPlacement(11, 6));
		state.playTurn(new WallPlacement(7, 3));
		state.playTurn(new WallPlacement(11, 4));
		state.playTurn(new WallPlacement(2, 4));
		state.playTurn(new WallPlacement(3, 6));
		state.playTurn(new Move(5, 3));
		state.playTurn(new Move(4, 3));
		state.playTurn(new Move(6, 3));
		state.playTurn(new Move(4, 2));
		state.playTurn(new Move(6, 4));
		state.playTurn(new Move(3, 2));
		state.playTurn(new Move(6, 5));
		state.playTurn(new Move(3, 3));
		state.playTurn(new Move(6, 6));
		state.playTurn(new Move(3, 4));
		state.playTurn(new Move(6, 7));
		state.playTurn(new Move(2, 4));
		state.playTurn(new Move(6, 8));
		state.playTurn(new Move(1, 4));
		state.playTurn(new Move(5, 8));
		state.playTurn(new WallPlacement(6, 7));
		state.playTurn(new Move(5, 7)); //p1
		state.playTurn(new Move(2, 4)); //p2
		state.playTurn(new Move(5, 8)); //p1
		state.playTurn(new Move(1, 4)); //p2
		//the above pattern of 4 moves was repeated indefinitely, neither found a path
		printBoardState(state);
		int a = Estimator.AStar(state, 1); //this one's fine
		assertTrue(a != Integer.MAX_VALUE);
		int b = Estimator.AStar(state, 2);
		System.out.println("welp shit");
		assertTrue(b != Integer.MAX_VALUE);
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
