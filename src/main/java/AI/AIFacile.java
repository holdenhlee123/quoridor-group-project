package AI;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

import Modele.QuoridorModele;
import Structures.*;

public class AIFacile extends AI{
	// Cet IA cherche seulement 1 coup dans l'avenir
	
	private final int CHOICES = Integer.MAX_VALUE;
	// maxTurn va choisir aléatoirement entre les meilleurs CHOICES coups

	HashMap<Integer, Integer> memo = new HashMap<>();
	// Associe le code (unique) d'un état à le meilleur évaluation trouvé à partir de cet état

	Random rand = new Random();
	
	@Override
	public Turn getTurn() throws InterruptedException {	
		// Vérification que c'est à l'IA à jouer
		if(currentState.getActivePlayer() != playerNum) {
			System.err.println("It is not the AI's turn!");
			return null;
		}
		
		Turn t;
		t = maxTurn(currentState, playerNum);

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
	
	private Turn maxTurn(QuoridorModele state, int player) throws InterruptedException {
		// A partir de l'état 'state',
		// renvoyer un coup parmi les CHOICES meilleurs coups pour le joueur 'player'
		// en cherchant 'depth' coups dans l'avenir

		//we really only need the score until we reach the outermost branch. maybe we call, a method, say, maxScore after that?

		int otherPlayer = ((player == 1) ? 2 : 1);

		LinkedList<EvaluatedTurn> allOptions = new LinkedList<>();
		
		try {
			for(Turn t : state.getValidTurns()) {
				if (Thread.interrupted()) throw new InterruptedException();
				QuoridorModele newState;
				newState = (QuoridorModele) state.clone();
				newState.playTurn(t);
				int value = Estimator.estimateTiebreaker(newState, player);
				allOptions.add(new EvaluatedTurn(t, value));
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
}