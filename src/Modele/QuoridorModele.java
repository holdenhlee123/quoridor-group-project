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
    lJ2 = dim / 2;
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
  public boolean validTurn(int ligne, int colonne) {
    return false;
  }

  // suppose a player of code joueurNum is at (ligneDep, colonneDep), see if that
  // player can go to ligneDes, colonneDes;
  public boolean validTurnHypothetical(int ligneDes, int colonneDes, int ligneDep, int colonneDep, int joueurNum) {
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
