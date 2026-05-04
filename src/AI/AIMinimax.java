package AI;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

import Modele.QuoridorModele;
import Structures.*;

public class AIMinimax extends AI{

	private final int MAXDEPTH = 1;
	// Profondeur maximal pour la recursion
	private final int CHOICES = 1;
	// maxTurn va choisir aléatoirement entre le meilleur CHOICES coups
	private final int AVERAGED = 1;
	// MaxScore rend le moyen des AVERAGED scores les plus hauts (chaque iteration)

	HashMap<String, Integer> memo;
	// Associe le code (unique) d'un état à le meilleur évaluation trouvé à partir de cet état

	//Things to take into account for memoisation (key):
	//(at least)
	//positions of players
	//positions of walls
	//amount of walls remaining for each player
	//potentially which player has the turn? to reduce it to one memo table instead of multiple
	// ^^^I think this is the play 
	//I think a string could be the best way to store all this.

	Random rand = new Random();

	@Override
	public Turn getTurn() {	
		Turn t;
		t = maxTurn(currentState, playerNum, MAXDEPTH);

		// Vérification de la validité du coup
		boolean valid = false;
		if(currentState.validTurn(t)) return t;
		else {
			System.err.println("Invalid move attempted!");
			return null;
		}
	}

	//idea: base move off of an average value of all of the possibilities of the next depth, 
	//rather than considering the opponent's single best move.
	//maybe an average of the best (let's say) 3 moves
	private Turn maxTurn(QuoridorModele state, int player, int depth) {
		// A partir de l'état 'state',
		// renvoyer un coup parmi les CHOICES meilleurs coups pour le joueur 'player'
		// en cherchant 'depth' coups dans l'avenir

		//we really only need the score until we reach the outermost branch. maybe we call, a method, say, maxScore after that?

		int otherPlayer = ((player == 1) ? 2 : 1);

		LinkedList<EvaluatedTurn> allOptions = new LinkedList<>();

		//TODO add a massive try/catch for cloning to this whole situation
		try {
			for(Turn t : state.getValidTurns()) {
				QuoridorModele newState;
				newState = (QuoridorModele) state.clone();
				// TODO Auto-generated catch block
				newState.playTurn(t);
				int value = -maxScoreAvg(newState, otherPlayer, depth - 1);
				// Basé sur le principe de 'somme nulle' on utilise la negation
				allOptions.add(new EvaluatedTurn(t, value));
			}
		} catch (CloneNotSupportedException e) {
			e.printStackTrace();
		}
		Collections.sort(allOptions);
		Collections.reverse(allOptions);
		// Trié dans l'ordre décroissant

		int nbChoices = Math.min(CHOICES, allOptions.size());
		Turn[] bestChoices = new Turn[nbChoices];
		for(int i = 0; i < nbChoices; i++) {
			// Les meilleurs 'nbChoices' options, car allOptions est décroissant
			bestChoices[i] = allOptions.remove().turn();
		}
		Turn answer = bestChoices[rand.nextInt(nbChoices)];
		return answer;
	}

	private int maxScoreAvg(QuoridorModele state, int player, int depth) {
		// A partir de l'état 'state',
		// renvoyer la meilleure valeur possible pour 'player' (le joueur dont c'est le tour)
		// après 'depth' coups 
		// en supposant que chaque joueur fait le meilleur coup pour lui-même (avec negamax)
		
		int otherPlayer = ((player == 1) ? 2 : 1);

		String code = getStateCode(state);

		int winner = state.getWinningPlayer();
		if(winner == player) {
			return Integer.MAX_VALUE;
		}
		else if(winner == otherPlayer) {
			return -Integer.MAX_VALUE;
		}
		else if(depth == 0) {
//			if(memo.containsKey(code)) {
//				return memo.get(code);
//			} else {
				int val = Estimator.estimate(state, player);	
//				memo.put(code, val);
				return val;
//			}
		} else {
			LinkedList<Integer> values = new LinkedList<>();
			try {
				for(Turn t : state.getValidTurns()) {
					QuoridorModele newState = (QuoridorModele) state.clone();
					newState.playTurn(t);
					int value = -maxScoreAvg(newState, otherPlayer, depth - 1);
					// Basé sur le principe de 'somme nulle' on utilise la negation
					values.add(value);
				}
			} catch (CloneNotSupportedException e) {
				e.printStackTrace();
			}
			Collections.sort(values);
			Collections.reverse(values);
			// Trié dans l'ordre décroissant

			int sum = 0;
			int count = 0;
			int nbToAvg = Math.min(AVERAGED, values.size());
			for(int i = 0; i < nbToAvg; i++) {
				// Les 'nbToAvg' valeurs les plus hauts, car valeurs est décroissant
				sum += values.remove();
				count++;
			}
			int answer = sum / count;
//			memo.put(code, answer);
			return answer;
		}
	}

	private String getStateCode(QuoridorModele state) {
		return null;
	}
}