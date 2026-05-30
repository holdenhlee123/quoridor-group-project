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
    int trials = Integer.parseInt(args[2]);
    int First_ai = Integer.parseInt(args[0]);
    int Second_ai = Integer.parseInt(args[1]);
    for(int trial = 0; trial < trials; trial++){
      boolean turn_AI1 = true;
      QuoridorModele modele = new QuoridorModele();
      modele.setWhoseTurn(1);
      AI ai1 = AIMaker.MakeAI(1, First_ai);
      AI ai2 = AIMaker.MakeAI(2, Second_ai);
      ai1.seedRandom(trial);
      ai2.seedRandom(trial);
      long start = System.currentTimeMillis();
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
      System.out.printf("[%d]:%d (%d ms) ", trial, modele.getWinningPlayer(), (System.currentTimeMillis() - start));
      if(modele.getWinningPlayer() == 1){
        ai1wins++;
      }else{
        ai2wins++;
      }
    }
    System.out.println();
    System.out.println(codeToName(First_ai) + " (first) wins: " + ai1wins + " "+ codeToName(Second_ai) + " wins: " + ai2wins);
  }
  
  public static String codeToName(int code) {
	  switch(code) {
	  case 0:
		  return "Random";
	  case 1:
		  return "Easy";
	  case 2:
		  return "Medium";
	  case 3:
		  return "Hard";
	  }
	  return "";
  }
}
