package Modele;

import java.util.*;
import java.lang.Math;

public class QuoridorModele {
  private int tableMur[][];
  private int nbMursJ1, nbMursJ2;
  int lJ1, cJ1, lJ2, cJ2;
  private int joueurCode[]; // 0 -> humain, les autres -> IAs
  private boolean isJoueur1 = true;
  private int dim;
  private int[][] dirsPion = { { 0, 1 }, { 0, -1 }, { 1, 0 }, { -1, 0 } };// pour checker les coups

  public QuoridorModele() {
    tableMur = new int[17][9];
    nbMursJ1 = 10;
    nbMursJ2 = 10;
    joueurCode = new int[2];
    dim = 9;
    lJ1 = 8;
    cJ1 = 4;
    lJ2 = 0;
    cJ2 = 4; 
  }

  public QuoridorModele(int dim, int nbMurs) {
    this.dim = dim;
    tableMur = new int[dim * 2 - 1][dim];
    nbMursJ1 = nbMurs;
    nbMursJ2 = nbMurs;
    joueurCode = new int[2];
    lJ1 = dim - 1;
    cJ1 = dim / 2;
    lJ2 = 0;
    cJ2 = dim / 2; // c'etait lJ2
  }

  public void setPlayer(int joueurNum, int joueurCode) {
    if (joueurNum < 0 || joueurNum > 1) {
      System.err.println("joueurNum invalide");
      return;
    }
    this.joueurCode[joueurNum] = joueurCode;
  }

  // take in a pair of coordinates, see if that displacement in that turn for that
  // player is possible
  // proposed name by Holden: validMove
  public boolean validTurn(int ligne, int colonne) {
    int currLigne = isJoueur1 ? lJ1 : lJ2;
    int currCol = isJoueur1 ? cJ1 : cJ2;
    int oppLigne = isJoueur1 ? lJ2 : lJ1;
    int oppCol = isJoueur1 ? cJ2 : cJ1;

    // Bounds check
    if (ligne < 0 || colonne < 0 || ligne >= dim || colonne >= dim)
      return false;

    // Cannot land on opponent
    if (ligne == oppLigne && colonne == oppCol)
      return false;

    int dL = ligne - currLigne;
    int dC = colonne - currCol;

    // check if the opponent is adjacent in each direction
    boolean oppRight = (oppLigne == currLigne && oppCol == currCol + 1);
    boolean oppLeft = (oppLigne == currLigne && oppCol == currCol - 1);
    boolean oppDown = (oppLigne == currLigne + 1 && oppCol == currCol);
    boolean oppUp = (oppLigne == currLigne - 1 && oppCol == currCol);


    // --- Normal 1-step moves ---

    // RIGHT
    if (dL == 0 && dC == 1)
      return tableMur[2 * currLigne][currCol] == 0;

    // LEFT
    if (dL == 0 && dC == -1)
      return tableMur[2 * currLigne][currCol - 1] == 0;

    // DOWN
    if (dL == 1 && dC == 0)
      return tableMur[2 * currLigne + 1][currCol] == 0;

    // UP
    if (dL == -1 && dC == 0)
      return tableMur[2 * currLigne - 1][currCol] == 0;

    // --- Jump moves ---

    // JUMP RIGHT
    if (dL == 0 && dC == 2 && oppRight && tableMur[2 * currLigne][currCol] == 0)
      return tableMur[2 * currLigne][currCol + 1] == 0;

    // JUMP LEFT
    if (dL == 0 && dC == -2 && oppLeft && tableMur[2 * currLigne][currCol - 1] == 0)
      return tableMur[2 * currLigne][currCol - 2] == 0;

    // JUMP DOWN
    if (dL == 2 && dC == 0 && oppDown && tableMur[2 * currLigne + 1][currCol] == 0)
      return tableMur[2 * currLigne + 3][currCol] == 0;

    // JUMP UP
    if (dL == -2 && dC == 0 && oppUp && tableMur[2 * currLigne - 1][currCol] == 0)
      return tableMur[2 * currLigne - 3][currCol] == 0;


    return false;
  }

  // suppose a player of code joueurNum is at (ligneDep, colonneDep), see if that
  // player can go to ligneDes, colonneDes;
  public boolean validTurnHypothetical(int ligneDes, int colonneDes, int ligneDep, int colonneDep, int joueurNum) {
    // Get opponent's current position
    int oppLigne, oppCol;
    if (joueurNum == 1) {
      oppLigne = lJ2;
      oppCol = cJ2;
    } else {
      oppLigne = lJ1;
      oppCol = cJ1;
    }

    // Bounds check
    if (ligneDes < 0 || colonneDes < 0 || ligneDes >= dim || colonneDes >= dim)
      return false;

    // Cannot land on opponent
    if (ligneDes == oppLigne && colonneDes == oppCol)
      return false;

    int dL = ligneDes - ligneDep;
    int dC = colonneDes - colonneDep;

    // check if the opponent is adjacent in each direction
    boolean oppRight = (oppLigne == ligneDep && oppCol == colonneDep + 1);
    boolean oppLeft = (oppLigne == ligneDep && oppCol == colonneDep - 1);
    boolean oppDown = (oppLigne == ligneDep + 1 && oppCol == colonneDep);
    boolean oppUp = (oppLigne == ligneDep - 1 && oppCol == colonneDep);

    // --- Normal 1-step moves ---

    // RIGHT
    if (dL == 0 && dC == 1)
      return tableMur[2 * ligneDep][colonneDep] == 0;

    // LEFT
    if (dL == 0 && dC == -1)
      return tableMur[2 * ligneDep][colonneDep - 1] == 0;

    // DOWN
    if (dL == 1 && dC == 0)
      return tableMur[2 * ligneDep + 1][colonneDep] == 0;

    // UP
    if (dL == -1 && dC == 0)
      return tableMur[2 * ligneDep - 1][colonneDep] == 0;

    // --- Jump moves ---

    // JUMP RIGHT
    if (dL == 0 && dC == 2 && oppRight && tableMur[2 * ligneDep][colonneDep] == 0)
      return tableMur[2 * ligneDep][colonneDep + 1] == 0;

    // JUMP LEFT
    if (dL == 0 && dC == -2 && oppLeft && tableMur[2 * ligneDep][colonneDep - 1] == 0)
      return tableMur[2 * ligneDep][colonneDep - 2] == 0;

    // JUMP DOWN
    if (dL == 2 && dC == 0 && oppDown && tableMur[2 * ligneDep + 1][colonneDep] == 0)
      return tableMur[2 * ligneDep + 3][colonneDep] == 0;

    // JUMP UP
    if (dL == -2 && dC == 0 && oppUp && tableMur[2 * ligneDep - 1][colonneDep] == 0)
      return tableMur[2 * ligneDep - 3][colonneDep] == 0;


    return false;
  }

  public void playTurn(int ligne, int colonne) {
    if (isJoueur1) {
      this.lJ1 = ligne;
      this.cJ1 = colonne;
    } else {
      this.lJ2 = ligne;
      this.cJ2 = colonne;
    }
    this.isJoueur1 = !this.isJoueur1;
  }

  public boolean canPlaceWall(int ligne, int colonne) {
    if ((isJoueur1 && nbMursJ1 == 0) || (!isJoueur1 && nbMursJ2 == 0) || ligne < 0 || colonne < 0)
      return false;
    if (ligne % 2 == 0) {
      return (ligne + 2 < dim * 2 - 1 && colonne < dim && tableMur[ligne][colonne] == 0
          && tableMur[ligne + 2][colonne] == 0 && !(tableMur[ligne + 1][colonne] != 0
              && !(colonne + 1 < dim && tableMur[ligne + 1][colonne + 1] != 0)));
    } else if (ligne % 2 == 1) {
      return (colonne + 1 < dim && tableMur[ligne][colonne] == 0 && tableMur[ligne][colonne + 1] == 0
          && !((ligne - 1 >= 0 && tableMur[ligne - 1][colonne] != 0)
              && (ligne + 1 < dim * 2 - 1 && tableMur[ligne + 1][colonne] != 0)));
    }
    return false;
  }

  public void placeWall(int ligne, int colonne) {
    if (ligne % 2 == 0) {
      this.tableMur[ligne][colonne] = isJoueur1 ? 1 : 2;

      this.tableMur[ligne + 2][colonne] = isJoueur1 ? 1 : 2;
    } else {

      this.tableMur[ligne][colonne] = isJoueur1 ? 1 : 2;

      this.tableMur[ligne][colonne + 1] = isJoueur1 ? 1 : 2;
    }
    this.isJoueur1 = !this.isJoueur1;
    if (isJoueur1) {
      nbMursJ1--;
    } else
      nbMursJ2--;

  }

  public int getWinningPlayer() {
    if (lJ1 == 0)
      return 1;
    else if (lJ2 == dim - 1)
      return 2;
    return 0;
  }

  public int getDimension() {
    return dim;
  }

  public int getLineP1() {
    return lJ1;
  }

  public int getColumnP1() {
    return cJ1;
  }

  public int getLineP2() {
    return lJ2;
  }

  public int getColumnP2() {
    return cJ2;
  }

  public int getActivePlayer() {
    int res = isJoueur1 ? 1 : 2;
    return res;
  }

  public int[][] getWalls() {
    return tableMur;
  }

}