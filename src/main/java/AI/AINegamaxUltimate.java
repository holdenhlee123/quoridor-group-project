package AI;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

import Modele.QuoridorModele;
import Structures.*;

public class AINegamaxUltimate extends AI{
	private final int ALL_DEPTH = 2;
	// Profondeur pour la recherche pour tous les coups
	private final int FOCUS_DEPTH = 5;
	// Profondeur pour la recherche pour les coups déterminées intéresants
	private final int CHOICES = Integer.MAX_VALUE;
	// maxTurn va choisir aléatoirement entre le meilleur CHOICES coups
		// 1 = deterministique, inf = tous les coups de même valeur 
	private final int AVERAGED = 1;
	// MaxScore rend le moyen des AVERAGED scores les plus hauts (chaque iteration)

	HashMap<Integer, Integer> memo = new HashMap<>();
	// Associe le code (unique) d'un état à le meilleur évaluation trouvé à partir de cet état

	Random rand = new Random();
	
	/*I think AI shouldn't have player number, should just give the best turn for current player. to be discussed*/

	@Override
	public Turn getTurn() throws InterruptedException {	
		// Vérification que c'est à l'IA à jouer
		if(currentState.getActivePlayer() != playerNum) {
			System.err.println("It is not the AI's turn!");
			return null;
		}
		
		Turn t;
		t = maxTurn(currentState, playerNum, ALL_DEPTH);

		// Vérification de la validité du coup
		if(currentState.validTurn(t)) return t;
		else {
			// Si pas valide (rare mais possible due à deuxième tente de AStar),
			// on renvoie un Move aléatoire.
			List<Move> options = currentState.getValidMoves();
			int size = options.size();
			int index = rand.nextInt(size);
			return options.get(index);
		}
	}
	
	private Turn maxTurn(QuoridorModele state, int player, int depth) throws InterruptedException {
		// A partir de l'état 'state',
		// renvoyer un coup parmi les CHOICES meilleurs coups pour le joueur 'player'
		// en cherchant 'depth' coups dans l'avenir

		//we really only need the score until we reach the outermost branch. maybe we call, a method, say, maxScore after that?

		int otherPlayer = ((player == 1) ? 2 : 1);

		LinkedList<EvaluatedTurn> allOptions = new LinkedList<>();
		
		try {
			for(Turn t : state.getValidTurns()) {
				QuoridorModele newState;
				newState = (QuoridorModele) state.clone();
				newState.playTurn(t);
				int value = -maxScoreAvg(newState, otherPlayer, Integer.MIN_VALUE+1, Integer.MAX_VALUE, depth - 1);
																						  //consider deleting this - 1
																//+1 car -MIN_VALUE = MIN_VALUE sinon (overflow(?))
				// Basé sur le principe de 'somme nulle' on utilise la negation
				
				allOptions.add(new EvaluatedTurn(t, value));
				
				//TODO DELETE
//				System.out.println("[AB] " + new EvaluatedTurn(t, value));
				
				//Note: pas de alpha beta ici, ça changerait rien
			}
		} catch (CloneNotSupportedException e) {
			e.printStackTrace();
		}
		Collections.sort(allOptions);
		Collections.reverse(allOptions);
		// Trié dans l'ordre décroissant

		int maxChoices = Math.min(CHOICES, allOptions.size());
		Turn[] bestChoices = new Turn[maxChoices];
		
		int bestScore = allOptions.peek().value(); //meilleur score trouvé
		
		int nbChoices = 0;
		for(int i = 0; i < maxChoices; i++) {
			EvaluatedTurn valuedOption = allOptions.remove();
			// On ajoute l'option seulement si sa valeur est égal à le meilleur valeur
			if(valuedOption.value() == bestScore) {
				bestChoices[i] = valuedOption.turn();
				nbChoices++;
			} else {
				break;
			}
		}
		Turn answer = bestChoices[rand.nextInt(nbChoices)];
		
		return answer;
	}

	private int maxScoreAvg(QuoridorModele state, int player, int lowerBound, int upperBound, int depth) throws InterruptedException {
		// A partir de l'état 'state',
		// renvoyer la meilleure valeur possible pour 'player' (le joueur dont c'est le tour)
		// après 'depth' coups 
		// en supposant que chaque joueur fait le meilleur coup pour lui-même (avec negamax)
		
		if (Thread.interrupted()) throw new InterruptedException();
		
		int otherPlayer = ((player == 1) ? 2 : 1);

		int code = state.hash_state();
		//TODO Test if memoisation is really any faster
		//TODO Same for alpha beta (although, surely)
		
		if(state.getWinningPlayer() != 0 || depth == 0) {
			if(memo.containsKey(code)) {
				return memo.get(code);
			} else {
				int val = Estimator.estimateTiebreaker(state, player);					
				memo.put(code, val);
				return val;
			}
		} else {
			LinkedList<Integer> values = new LinkedList<>();
			try {
				int bestSoFar = Integer.MIN_VALUE+1;
				
				for(Turn t : state.getValidTurns()) {
					QuoridorModele newState = (QuoridorModele) state.clone();
					newState.playTurn(t);
					int value = -maxScoreAvg(newState, otherPlayer, -upperBound, -lowerBound, depth - 1);
					// Basé sur le principe de 'somme nulle' on utilise la negation
					values.add(value);
					
					//alpha-beta
					bestSoFar = Math.max(bestSoFar, value); 
					lowerBound = Math.max(lowerBound, bestSoFar); 
						//cet position est preuvé mieux
					if(lowerBound >= upperBound)  //TODO 'should' be >=
						//l'adversaire (selon ce profondeur) ne lasserai cet joueur ici, il y a un meilleur option pour l'adversaire
						break;
				}
			} catch (CloneNotSupportedException e) {
				e.printStackTrace();
			}
			
			//renvoyer le moyen des AVERAGED meilleurs coups.
			//NOTE: car c'est forcement <= a le max possible
			//cet valeur vas peut-être décroisse le 'pruning' (moins efficace)
			
			Collections.sort(values);
			Collections.reverse(values);
			// Trié dans l'ordre décroissant

			//TODO error checking for no options!
			int sum = 0;
			int count = 0;
			int nbToAvg = Math.min(AVERAGED, values.size());
			for(int i = 0; i < nbToAvg; i++) {
				// Les 'nbToAvg' valeurs les plus hauts, car valeurs est décroissant
				sum += values.remove();
				count++;
			}
			int answer = sum / count;
			memo.put(code, answer);
			return answer;
		}
	}
}