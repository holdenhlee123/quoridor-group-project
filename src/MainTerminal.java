import java.util.Scanner;

import Modele.*;

public class MainTerminal {

  public static void main(String[] args) throws Exception {
    QuoridorModele modele = new QuoridorModele();
    int[][] murs = modele.getWalls();
    Scanner s = new Scanner(System.in);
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

      for (int i = 0; i < modele.getDimension() * 2 - 1; i++) {
        System.out.print("[");
        for (int j = 0; j < modele.getDimension(); j++) {
          System.out.print(murs[i][j]);
        }
        System.out.println("]");
      }

      String action = s.next();
      if (action.equals("move")) {
        int lig = s.nextInt();
        int col = s.nextInt();
        if (modele.validTurn(lig, col)) {

          modele.playTurn(lig, col);
          System.out.println("moved to " + lig + ", " + col);
        } else
          System.out.println("Unable to move to " + lig + ", " + col);

      } else if (action.equals("wall")) {
        int lig = s.nextInt();
        int col = s.nextInt();
        if (modele.canPlaceWall(lig, col)) {
          modele.placeWall(lig, col);
          System.out.println("PLaced a wall at " + lig + ", " + col);
        } else
          System.out.println("Couldnt place a wall at " + lig + " , " + col);
        murs = modele.getWalls();
      } else
        System.out.println("cmd not implemented");
    }

  }
}
