import java.util.Scanner;

import AI.AI;
import Controller.AIMaker;
import Modele.QuoridorModele;
import Structures.Turn;

public class Main_AIvsAI_test {

  public static void main(String[] args) throws Exception {
    Scanner s = new Scanner(System.in);
    if(args.length !=3){
        System.out.println("Usage: java Main_AIvsAI <difficulty AI1> <difficulty AI2> <number of tests>");
        return;
    }
    int ai1wins = 0, ai2wins = 0;
    int counter = Integer.parseInt(args[2]);
    int First_ai = Integer.parseInt(args[0]);
    int Second_ai = Integer.parseInt(args[1]);
    while(ai1wins + ai2wins < counter){
      boolean turn_AI1 = true;
      QuoridorModele modele = new QuoridorModele();
      modele.setWhoseTurn(1);
      AI ai1 = AIMaker.MakeAI(1, First_ai);
      AI ai2 = AIMaker.MakeAI(2, Second_ai);
      while (modele.getWinningPlayer() == 0) {
        if (turn_AI1) {
            ai1.loadState(modele);
            Turn turn = ai1.getTurn();
            //System.out.println(turn.getLine() + " " + turn.getColumn());
            modele.playTurn(turn);
            turn_AI1 = false;
        } else {
            ai2.loadState(modele);
            Turn turn = ai2.getTurn();
            //System.out.println(turn.getLine() + " " + turn.getColumn());
            modele.playTurn(turn);
            turn_AI1 = true;
        }
      }
      if(modele.getWinningPlayer() == 1){
        ai1wins++;
      }else{
        ai2wins++;
      }
      System.out.println("AI1 wins: " + ai1wins + " AI2 wins: " + ai2wins);
    }
  }
}
