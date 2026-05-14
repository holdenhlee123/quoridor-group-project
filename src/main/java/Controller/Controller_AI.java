package Controller;

import AI.*;


public class Controller_AI{

  public static AI MakeAI(int whoIAm, int difficulty) {
    AI ai;
    assert (difficulty >= 0 && difficulty <= 4);
    switch (difficulty) {
      case 0:
        System.err.println("I'm AI " + whoIAm + " and i use NAIVE WALKER");
        ai = new AINaiveWalker();
        break;
      case 1:
        System.err.println("I'm AI " + whoIAm + " and i use NEGAMAX algo");
        ai = new AINegamax();
        break;
      case 2:
        System.err.println("I'm AI " + whoIAm + " and i use RANDOM");
        ai = new AIRandom();
        break;
      case 3:
        System.out.println("testAI_001");
        ai = new testAI_001();
        break;
      default:
        System.err.println("I'm AI " + whoIAm + " and i use NAIVE WALKER in DEFAULT");
        ai = new AINaiveWalker();
        break;
    }
    ai.setNumPlayer(whoIAm);
    return ai;
  }

  /*@Override
  public void miseAJour() {
    Turn turn;
    if (modele.getJoueurActuel() == whoIAm && !modele.estFini()) {
      try {
        ai.coupAdversaire(modele.getGaufre());
      } catch (Exception e) {
      }
      turn = ai.coupAJouer();
      modele.jouerCoupSansHistorique(turn.ligne, turn.colonne);
    }
  }*/
}