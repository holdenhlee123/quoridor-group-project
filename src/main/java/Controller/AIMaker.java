package Controller;

import AI.*;
import Modele.QuoridorModele;
import Structures.Gamefile;
import Structures.Turn;

public class AIMaker{
	private AI player_AI1;
	private AI player_AI2;

	public AIMaker(Gamefile gamefile){
		this.player_AI1 = gamefile.p1AICode >= 0 ? MakeAI(1, gamefile.p1AICode) : null;
		this.player_AI2 = gamefile.p2AICode >= 0 ? MakeAI(2, gamefile.p2AICode) : null;
	}

  	public static AI MakeAI(int whoIAm, int difficulty) {
		AI ai;
		assert (difficulty >= 0 && difficulty <= 4);
		switch (difficulty) {
			case 0:
				System.err.println("I'm AI " + whoIAm + " and i use NAIVE WALK");
				ai = new AINaiveWalker();
				break;
			case 1:
				System.err.println("I'm AI " + whoIAm + " and i use nega algo");
				ai = new AINegamax();
				break;
			case 2:
				System.err.println("I'm AI " + whoIAm + " and i use nega AB algo");
				ai = new AINegamaxAlphaBeta();
//				System.err.println("I'm AI " + whoIAm + " and i am DAVIN");
//				ai = new AI_Davin();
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

	public boolean isCurrentPlayerAI(QuoridorModele modele) {
		return getCurrentAI(modele) != null;
	}

	private AI getCurrentAI(QuoridorModele modele) {
		return modele.getActivePlayer() == 1 ? player_AI1 : player_AI2;
	}

	public void playAITurnIfNeeded(QuoridorModele modele) {
		AI ai = getCurrentAI(modele);

		if (ai == null || modele.getWinningPlayer() != 0) {
			return;
		}

		ai.loadState(modele);
		Turn turn = ai.getTurn();

		if (turn != null && modele.validTurn(turn)) {
			modele.playTurn(turn);
			return;
		}
		return;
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