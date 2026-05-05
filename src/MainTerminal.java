import java.util.*;
import Structures.*;
import Modele.*;

public class MainTerminal {

  public static void main(String[] args) throws Exception {
    QuoridorModele modele = new QuoridorModele();
    int[][] murs = modele.getWalls();
    Scanner s = new Scanner(System.in);
    while (modele.getWinningPlayer() == 0) {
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
        System.out.println("P1 : " + modele.getLineP1() + ", " + modele.getColumnP1());
        System.out.println("P2 : " + modele.getLineP2() + ", " + modele.getColumnP2());
        System.out.println("Wall P1: " + modele.getWallNbP1());
        System.out.println("Wall P2: " + modele.getWallNbP2());
        System.out.println("Player " + modele.getWhoseTurn());

      } else if (action.equals("redo")) {
        modele.redo();
      } else if (action.equals("undo")) {
        modele.undo();
      } else if (action.equals("save")) {
        String filename = s.next();
        modele.save(filename);
      } else if (action.equals("load")) {
        String filename = s.next();
        modele = QuoridorModele.load(filename);
        murs = modele.getWalls();
      }

    }
    s.close();
    System.out.print("PLayer " + modele.getWinningPlayer() + " won");
  }
}
