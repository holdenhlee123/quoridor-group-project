import AI.*;
import Controller.Controller_AI;
import Modele.*;
import Structures.*;
import java.util.*;

public class Main_AIvsAI {

  public static void main(String[] args) throws Exception {
    QuoridorModele modele = new QuoridorModele();
    int[][] murs = modele.getWalls();
    Scanner s = new Scanner(System.in);
    boolean turn_AI1 = true;
    if(args.length !=2){
        System.out.println("Usage: java Main_AIvsAI <difficulty AI1> <difficulty AI2>");
        return;
    }
    AI ai1 = Controller_AI.MakeAI(1, Integer.parseInt(args[0]));
    AI ai2 = Controller_AI.MakeAI(2, Integer.parseInt(args[1]));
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

      if(modele.getWinningPlayer() != 0){
        break;
      }

      if (turn_AI1) {
          ai1.loadState(modele);
          Turn turn = ai1.getTurn();
          System.out.println(turn.getLine() + " " + turn.getColumn());
          modele.playTurn(turn);
          turn_AI1 = false;
      } else {
          ai2.loadState(modele);
          Turn turn = ai2.getTurn();
          System.out.println(turn.getLine() + " " + turn.getColumn());
          modele.playTurn(turn);
          turn_AI1 = true;
      }
    }
  }
}
