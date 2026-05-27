import java.util.*;

import AI.Pathfinder;
import Structures.*;
import Modele.*;

public class MainTerminal {

  public static void main(String[] args) throws Exception {
    Gamefile game = new Gamefile("P1", "P2", 1, 2, true);
    int[][] murs = game.modele.getWalls();
    Scanner s = new Scanner(System.in);
    while (game.modele.getWinningPlayer() == 0) {
      for (int i = 0; i < game.modele.getDimension(); i++) {
        // row of squares
        for (int j = 0; j < game.modele.getDimension(); j++) {
          if (i == game.modele.getLineP1() && j == game.modele.getColumnP1())
            System.out.print("P1 ");
          else if (i == game.modele.getLineP2() && j == game.modele.getColumnP2())
            System.out.print("P2 ");
          else
            System.out.print("   ");

          // vertical wall between (i,j) and (i,j+1)
          if (j < game.modele.getDimension() - 1) {
            if (murs[2 * i][j] == 1 || murs[2 * i][j] == -1)
              System.out.print("1");
            else if (murs[2 * i][j] == 2 || murs[2 * i][j] == -2)
              System.out.print("2");
            else
              System.out.print("|");
          }
        }
        System.out.println();

        // row of horizontal walls between row i and i+1
        if (i < game.modele.getDimension() - 1) {
          for (int j = 0; j < game.modele.getDimension(); j++) {
            if (murs[2 * i + 1][j] == 1 || murs[2 * i + 1][j] == -1)
              System.out.print("=1=");
            else if (murs[2 * i + 1][j] == 2 || murs[2 * i + 1][j] == -2)
              System.out.print("=2=");
            else
              System.out.print("---");

            // intersection between columns
            if (j < game.modele.getDimension() - 1)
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
        if (!game.modele.validTurn(m)) {
          System.out.println("invalid move");
        } else {
          game.modele.playTurn(m);
          System.out.println("played move");
        }
      } else if (action.equals("wall")) {
        int lig = s.nextInt();
        int col = s.nextInt();
        WallPlacement m = new WallPlacement(lig, col);
        if (!game.modele.validTurn(m)) {
          System.out.println("invalid move");
        } else {
          game.modele.playTurn(m);
          System.out.println("played move");
        }
      } else if (action.equalsIgnoreCase("validTurns")) {
        long start = System.nanoTime();
        Set<Turn> validturns = game.modele.getValidTurnsOnPath();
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
        System.out.println("PATH : " + Pathfinder.getPath(game.modele, 1).toString());

        long end = System.nanoTime();
        long elapsedNs = end - start;
        double elapsedMs = elapsedNs / 1_000_000.0;

        System.out.printf("Elapsed: %.3f ms%n", elapsedMs);
      } else if (action.equals("Table")) {

        for (int i = 0; i < game.modele.getDimension() * 2 - 1; i++) {
          System.out.print("[");
          for (int j = 0; j < game.modele.getDimension(); j++) {
            System.out.print(murs[i][j]);
          }
          System.out.println("]");
        }
        System.out.println("P1 : " + game.modele.getLineP1() + ", " + game.modele.getColumnP1());
        System.out.println("P2 : " + game.modele.getLineP2() + ", " + game.modele.getColumnP2());
        System.out.println("Wall P1: " + game.modele.getWallNbP1());
        System.out.println("Wall P2: " + game.modele.getWallNbP2());
        System.out.println("Player " + game.modele.getWhoseTurn());

      } else if (action.equals("redo")) {
        game.modele.redo();
      } else if (action.equals("undo")) {
        game.modele.undo();
      } else if (action.equals("save")) {
        String filename = s.next();
        game.save(filename);
      } else if (action.equals("load")) {
        String filename = s.next();
        game = Gamefile.load(filename);
        murs = game.modele.getWalls();

      } else if (action.equals("switch")) {
        if (game.modele.getActivePlayer() == 1)
          game.modele.setWhoseTurn(2);
        else
          game.modele.setWhoseTurn(1);
      }

    }
    s.close();
    System.out.print("PLayer " + game.modele.getWinningPlayer() + " won");
  }
}
