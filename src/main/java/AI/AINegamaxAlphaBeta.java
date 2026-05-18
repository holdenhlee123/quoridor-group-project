package AI;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

import Modele.QuoridorModele;
import Structures.*;

public class AINegamaxAlphaBeta extends AI{

	public int count = 0;
	public int count2 = 0;	
	
	private final int MAXDEPTH = 2;
	// Profondeur maximal pour la recursion
	private final int CHOICES = 2;
	// maxTurn va choisir aléatoirement entre le meilleur CHOICES coups
	private final int AVERAGED = 1;
	// MaxScore rend le moyen des AVERAGED scores les plus hauts (chaque iteration)

	HashMap<String, Integer> memo;
	// Associe le code (unique) d'un état à le meilleur évaluation trouvé à partir de cet état

	Random rand = new Random();
	
	/*I think AI shouldn't have player number, should just give the best turn for current player. to be discussed*/

	@Override
	public Turn getTurn() {	
		// Vérification que c'est à l'IA à jouer
		if(currentState.getActivePlayer() != playerNum) {
			System.err.println("It is not the AI's turn!");
			return null;
		}
		
		Turn t;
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
	
	private Turn maxTurn(QuoridorModele state, int player, int depth) {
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
				int value = -maxScoreAvg(newState, otherPlayer, depth - 1);
				
				//TODO DELETE
//				System.out.println("for the turn " + t + "The score is " + value + " for player " + player);
				
				// Basé sur le principe de 'somme nulle' on utilise la negation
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
				//TODO DELETE
//				System.out.println("[" +player + "] : " + valuedOption);
				nbChoices++;
			} else {
				//TODO DELETE
//				System.out.println("[" +player + " NEXT BEST] : " + valuedOption);
				break;
			}
		}
		Turn answer = bestChoices[rand.nextInt(nbChoices)];
		
		//TODO DELETE
		System.out.println(player + " chooses " + answer);
		
		return answer;
	}

	private int maxScoreAvg(QuoridorModele state, int player, int depth) {
		count++;
		
		// A partir de l'état 'state',
		// renvoyer la meilleure valeur possible pour 'player' (le joueur dont c'est le tour)
		// après 'depth' coups 
		// en supposant que chaque joueur fait le meilleur coup pour lui-même (avec negamax)
		
		int otherPlayer = ((player == 1) ? 2 : 1);

//		String code = getStateCode(state);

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
				int val = Estimator.estimateTiebreaker(state, player);					
//				memo.put(code, val);
				return val;
//			}
		} else {
			LinkedList<Integer> values = new LinkedList<>();
			count2++;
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
//			memo.put(code, answer);
			return answer;
		}
	}

	public String getStateCode(QuoridorModele state) {
		// (ce fonction suppose que il y a deux joueurs,
		// que chaque joueur commence avec 10 murs,
		// et que le position d'un joueur peut être stocké (x, x)
		// et d'un mur (x, xx)
		
		String code = "";
		// Joueur dont c'est le tour
		code += state.getActivePlayer();
		// Position des joueurs
		code += String.valueOf(state.getLineP1()) + String.valueOf(state.getColumnP1());
		code += String.valueOf(state.getLineP2()) + String.valueOf(state.getColumnP2());
		// Nombre des murs restant pour chaque joueur
		code += String.format("%02d", state.getWallNbP1());
		code += String.format("%02d", state.getWallNbP2());
		// Position des murs
		int[][] walls = state.getWalls();
		String wallsCode = "";
		for(int i = 0; i < walls.length; i++) {
			for(int j = 0; j < walls[0].length; j++) {
				//plus efficace si on ignore quel joueur a placé le mur (moins calculs redondants)
				if(walls[i][j] != 0) {
					code += String.valueOf(i) + String.format("%02d", j);
				}
			}
		}
		//(don't need to left justify because no info after wall positions)

		return code;
	}
}