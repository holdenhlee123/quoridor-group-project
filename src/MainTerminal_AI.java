import AI.*;
import Controller.Controller_AI;
import Modele.*;
import Structures.*;
import java.util.*;

public class MainTerminal_AI {

  public static void main(String[] args) throws Exception {
    QuoridorModele modele = new QuoridorModele();
    int[][] murs = modele.getWalls();
    Scanner s = new Scanner(System.in);
    boolean AI_turn = false;
    AI ai = Controller_AI.MakeAI(2, 0);
    while (true) {
      for (int i = 0; i < modele.getDimension(); i++) {
        // row of squares
        for (int j = 0; j < modele.getDimension(); j++) {
          if (i == modele.getLineP1() && j == modele.getColumnP1())
            System.out.print("P1 ");
          else if (i == modele.getLineP2() && j == modele.getColumnP2())
            System.out.print("P2 ");
          else
            System.out.print("   ");

          // vertical wall between (i,j) and (i,j+1)
          if (j < modele.getDimension() - 1) {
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
        if (i < modele.getDimension() - 1) {
          for (int j = 0; j < modele.getDimension(); j++) {
            if (murs[2 * i + 1][j] == 1)
              System.out.print("=1=");
            else if (murs[2 * i + 1][j] == 2)
              System.out.print("=2=");
            else
              System.out.print("---");

            // intersection between columns
            if (j < modele.getDimension() - 1)
              System.out.print("+");
          }
          System.out.println();
        }
      }

        if (AI_turn) {
            ai.loadState(modele);
            Turn turn = ai.getTurn();
            System.out.println(turn.getLine() + " " + turn.getColumn());
            modele.playTurn(turn);
            AI_turn = false;
        } else {
            String action = s.next();
            if (action.equals("move")) {
                int lig = s.nextInt();
                int col = s.nextInt();
                Move m = new Move(lig, col);
                if (!modele.validTurn(m)) {
                System.out.println("invalid move");
                } else {
                modele.playTurn(m);
                System.out.println("played move");
                }
            } else if (action.equals("wall")) {
                int lig = s.nextInt();
                int col = s.nextInt();
                WallPlacement m = new WallPlacement(lig, col);
                if (!modele.validTurn(m)) {
                System.out.println("invalid move");
                } else {
                modele.playTurn(m);
                System.out.println("played move");
                }
            } else if (action.equals("validTurns")) {
                List<Turn> validturns = modele.getValidTurns();
                for (Turn t : validturns) {
                if (t.isMove()) {
                    System.out.println("Move " + t.getLine() + ", " + t.getColumn());
                }
                }
                for (Turn t : validturns) {
                if (t.isWallPlacement()) {
                    System.out.println("wall placement " + t.getLine() + ", " + t.getColumn());
                }
                }
            } else if (action.equals("Table")) {

                for (int i = 0; i < modele.getDimension() * 2 - 1; i++) {
                System.out.print("[");
                for (int j = 0; j < modele.getDimension(); j++) {
                    System.out.print(murs[i][j]);
                }
                System.out.println("]");
                }
            } else if (action.equals("GetValidMoves")) {
                int lig = s.nextInt();
                int col = s.nextInt();
                List<Move> validmoves = modele.getValidMovesHypothetical(lig, col, 1);
                for (Move m : validmoves) {
                System.out.println("valid move " + m.getLine() + ", " + m.getColumn());
                }
            }
            AI_turn = true;
        }
    }
  }
}
