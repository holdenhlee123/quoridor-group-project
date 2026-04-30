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
    tableMur = new int[17][17];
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
    tableMur = new int[dim * 2 - 1][dim * 2 - 1];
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

  public boolean validTurnHypothetical(int ligneDes, int colonneDes, int ligneDep, int colonneDep, int joueurNum) {
    return false;
  }

  public boolean validTurn(int ligne, int colonne) {
    // target must be in bounds and not occupied
    if (ligne < 0 || ligne >= dim || colonne < 0 || colonne >= dim)
      return false;
    if ((ligne == lJ1 && colonne == cJ1) || (ligne == lJ2 && colonne == cJ2))
      return false;

    int curL = isJoueur1 ? lJ1 : lJ2;
    int curC = isJoueur1 ? cJ1 : cJ2;
    int othL = isJoueur1 ? lJ2 : lJ1;
    int othC = isJoueur1 ? cJ2 : cJ1;

    for (int[] d : dirsPion) {
      int nL = curL + d[0];
      int nC = curC + d[1];

      // wall between current player and neighbor
      int wL = 2 * curL + d[0];
      int wC = 2 * curC + d[1];
      if (tableMur[wL][wC] > 0)
        continue; // blocked by wall

      // simple move: neighbor is the target and it's empty
      if (nL == ligne && nC == colonne)
        return true;

      // jump: neighbor is the other player, try to land behind them
      if (nL == othL && nC == othC) {
        int jL = nL + d[0];
        int jC = nC + d[1];
        int jwL = 2 * nL + d[0];
        int jwC = 2 * nC + d[1];
        if (jL >= 0 && jL < dim && jC >= 0 && jC < dim
            && (tableMur[jwL][jwC] == 0)
            && jL == ligne && jC == colonne)
          return true;
      }
    }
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
    if (ligne % 2 == 0) {

      return (ligne + 1 < this.dim && tableMur[ligne][colonne] == 0 && tableMur[ligne + 1][colonne] == 0);
    } else {
      return (colonne + 1 < this.dim && tableMur[ligne][colonne] == 0 && tableMur[ligne][colonne + 1] == 0);
    }

  }

  public void placeWall(int ligne, int colonne) {
    if (ligne % 2 == 0) {
      this.tableMur[ligne][colonne] = isJoueur1 ? 1 : 2;

      this.tableMur[ligne + 1][colonne] = isJoueur1 ? 1 : 2;
    } else {

      this.tableMur[ligne][colonne] = isJoueur1 ? 1 : 2;

      this.tableMur[ligne][colonne + 1] = isJoueur1 ? 1 : 2;
    }

    this.isJoueur1 = !this.isJoueur1;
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
