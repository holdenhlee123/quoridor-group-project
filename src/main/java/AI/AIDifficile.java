package AI;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

import Modele.QuoridorModele;
import Structures.*;

public class AIDifficile extends AI{
	private final int MAXDEPTH = 3;
	// Profondeur maximal pour la recursion
	private final int CHOICES = Integer.MAX_VALUE;
	// maxTurn va choisir aléatoirement entre les meilleurs CHOICES coups
	private final int AVERAGED = 1;
	// MaxScore rend le moyen des AVERAGED scores les plus hauts (chaque iteration)

	HashMap<Integer, Integer> memo = new HashMap<>();
	// Associe le code (unique) d'un état à le meilleur évaluation trouvé à partir de cet état

	//Random rand = new Random();
	
	@Override
	public Turn getTurn() throws InterruptedException {	
		// Vérification que c'est à l'IA à jouer
		if(currentState.getActivePlayer() != playerNum) {
			System.err.println("It is not the AI's turn!");
			return null;
		}
		
		Turn t;
		int numWalls = (currentState.getActivePlayer() == 1) ? currentState.getWallNbP1() : currentState.getWallNbP2();
		if(numWalls == 0)
			t = Pathfinder.getPath(currentState, playerNum).remove(0);
			//Quand il n'a plus de murs, il suit le plus court chemin
		else 
			t = maxTurn(currentState, playerNum, MAXDEPTH);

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
				
				//Note: pas de alpha beta ici, ça changerait rien
			}
		} catch (CloneNotSupportedException e) {
			e.printStackTrace();
		}
		Collections.sort(allOptions);
		Collections.reverse(allOptions);
		// Trié dans l'ordre décroissant

		int numWalls = (currentState.getActivePlayer() == 1) ? currentState.getWallNbP1() : currentState.getWallNbP2();
		
		int choices = CHOICES;
		if(numWalls == 0) {
			choices = 1; // il faut eviter l'aléatoire quand on n'a plus des murs, sinon il boucle souvent entre 2 cases
		}
		
		int maxChoices = Math.min(choices, allOptions.size());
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
					if(lowerBound >= upperBound)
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

			if(values.size() == 0) {
				System.err.println("No possible moves at this branch");
				return Integer.MIN_VALUE;
			}
			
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