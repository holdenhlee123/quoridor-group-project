package Modele;

import java.util.*;
import java.io.*;
import Structures.*;

public class QuoridorModele implements Cloneable, Serializable {
  private int tableMur[][];
  private int nbMursJ1, nbMursJ2;
  int lJ1, cJ1, lJ2, cJ2;
  private boolean isJoueur1 = true;
  private int dim;
  private int[][] dirsPion = { { 0, 1 }, { 0, -1 }, { 1, 0 }, { -1, 0 } };// pour checker les coups
  private static final long serialVersionUID = 6969;

  private Stack<Turn> undoStack = new Stack<>();
  private Stack<Turn> redoStack = new Stack<>();

  public QuoridorModele() {
    tableMur = new int[17][9];
    nbMursJ1 = 10;
    nbMursJ2 = 10;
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
    lJ1 = dim - 1;
    cJ1 = dim / 2;
    lJ2 = 0;
    cJ2 = dim / 2;
  }

  // WILL BREAK UNDO REDO IF EXECUTED DURING A GAME WARNING WARNING WARNING !!!!!
  public void setWhoseTurn(int WhoseTurnIsIt) {
    if (WhoseTurnIsIt == 1) {
      this.isJoueur1 = true;
    } else if (WhoseTurnIsIt == 2) {
      this.isJoueur1 = false;
    }
  }

  // take in a pair of coordinates, see if that displacement in that turn for that
  // player is possible

  public boolean validMove(int ligne, int colonne) {
    int currLigne = isJoueur1 ? lJ1 : lJ2;
    int currCol = isJoueur1 ? cJ1 : cJ2;
    int joueurNum = isJoueur1 ? 1 : 2;
    return validMoveHypothetical(ligne, colonne, currLigne, currCol, joueurNum);
  }

  public boolean validMoveHypothetical(int ligneDes, int colonneDes, int ligneDep, int colonneDep, int joueurNum) {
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

    try {
      // JUMP diagonally DOWN RIGHT

      if (dL == 1 && dC == 1) {
        if ((colonneDep + 1 >= dim || tableMur[2 * ligneDep][colonneDep + 1] != 0) && oppRight) {
          return (tableMur[2 * ligneDep + 1][colonneDep + 1] == 0) && (tableMur[2 * ligneDep][colonneDep] == 0);
        } else if ((2 * ligneDep + 3 >= 2 * dim - 1 || tableMur[2 * ligneDep + 3][colonneDep] != 0) && oppDown) {
          return (tableMur[2 * ligneDep + 2][colonneDep] == 0) && (tableMur[2 * ligneDep + 1][colonneDep] == 0);
        }
      }

      // JUMP diagonally DOWN LEFT

      if (dL == 1 && dC == -1) {
        if ((colonneDep - 2 < 0 || tableMur[2 * ligneDep][colonneDep - 2] != 0) && oppLeft) {
          return (tableMur[2 * ligneDep + 1][colonneDep - 1] == 0) && (tableMur[2 * ligneDep][colonneDep - 1] == 0);
        } else if ((2 * ligneDep + 3 >= 2 * dim - 1 || tableMur[2 * ligneDep + 3][colonneDep] != 0) && oppDown) {
          return (tableMur[2 * ligneDep + 2][colonneDep - 1] == 0) && (tableMur[2 * ligneDep + 1][colonneDep] == 0);
        }
      }
      // JUMP diagonally UP LEFT

      if (dL == -1 && dC == -1) {
        if ((colonneDep - 2 < 0 || tableMur[2 * ligneDep][colonneDep - 2] != 0) && oppLeft) {
          return tableMur[2 * ligneDep - 1][colonneDep - 1] == 0 && (tableMur[2 * ligneDep][colonneDep - 1] == 0);
        } else if ((2 * ligneDep - 3 < 0 || tableMur[2 * ligneDep - 3][colonneDep] != 0) && oppUp) {
          return tableMur[2 * ligneDep - 2][colonneDep - 1] == 0 && (tableMur[2 * ligneDep - 1][colonneDep] == 0);
        }
      }
      // JUMP diagonally UP RIGHT

      if (dL == -1 && dC == 1) {
        if ((colonneDep + 1 >= dim || tableMur[2 * ligneDep][colonneDep + 1] != 0) && oppRight) {
          return tableMur[2 * ligneDep - 1][colonneDep + 1] == 0 && (tableMur[2 * ligneDep][colonneDep] == 0);
        } else if ((2 * ligneDep - 3 < 0 || tableMur[2 * ligneDep - 3][colonneDep] != 0) && oppUp) {
          return tableMur[2 * ligneDep - 2][colonneDep] == 0 && (tableMur[2 * ligneDep - 1][colonneDep] == 0);
        }
      }
    } catch (Exception e) {
      System.err.println("Out of bound");
      return false;
    }
    return false;
  }

  // From a given line and column (and player), return all moves that the player
  // could hypothetically do from that position
  public List<Move> getValidMovesHypothetical(int ligneDep, int colonneDep, int joueurNum) {
    // Get opponent's current position
    int oppLigne, oppCol;
    if (joueurNum == 1) {
      oppLigne = lJ2;
      oppCol = cJ2;
    } else {
      oppLigne = lJ1;
      oppCol = cJ1;
    }

    // check if the opponent is adjacent in each direction
    boolean oppRight = (oppLigne == ligneDep && oppCol == colonneDep + 1);
    boolean oppLeft = (oppLigne == ligneDep && oppCol == colonneDep - 1);
    boolean oppDown = (oppLigne == ligneDep + 1 && oppCol == colonneDep);
    boolean oppUp = (oppLigne == ligneDep - 1 && oppCol == colonneDep);

    boolean[] oppDirs = {oppRight, oppLeft, oppDown, oppUp};

    // determine directions to check
    // order of dirsPion: right, left, down, up
    List<int[]> checkDirs = new ArrayList<>();
    for (int i = 0; i < 4; i++) {
      int[] dir = dirsPion[i];
      if (!oppDirs[i])
        checkDirs.add(dirsPion[i]);
      else { // add jump and diagonal moves to checkDirs if opponent is adjacent
        int[] jump = { dir[0] * 2, dir[0] * 2 };
        checkDirs.add(jump);

        int[] ortho = { 1 - Math.abs(dir[0]), 1 - Math.abs(dir[1]) };
        int[] diag1 = { dir[0] + ortho[0], dir[1] + ortho[1] };
        int[] diag2 = { dir[0] - ortho[0], dir[1] - ortho[1] };
        checkDirs.add(diag1);
        checkDirs.add(diag2);
      }
    }

    List<Move> validMoves = new ArrayList<>();
    Iterator<int[]> it = checkDirs.iterator();
    while (it.hasNext()) {
      int[] dir = it.next();
      int ligneDes = ligneDep + dir[0];
      int colonneDes = colonneDep + dir[1];
      if (validMoveHypothetical(ligneDes, colonneDes, ligneDep, colonneDep, joueurNum))
        validMoves.add(new Move(ligneDes, colonneDes));
    }

    return validMoves;
  }

  public void playMove(int ligne, int colonne) {

    if (isJoueur1) {
      this.lJ1 = ligne;
      this.cJ1 = colonne;
    } else {
      this.lJ2 = ligne;
      this.cJ2 = colonne;
    }
    this.isJoueur1 = !this.isJoueur1;
  }

  // for can placeWall;
  private boolean bfsCanReach(int startL, int startC, int goalL) {
    boolean[][] visited = new boolean[dim][dim];
    Queue<int[]> queue = new LinkedList<>();
    queue.add(new int[] { startL, startC });
    visited[startL][startC] = true;

    while (!queue.isEmpty()) {
      int[] pos = queue.poll();
      int l = pos[0], c = pos[1];
      if (l == goalL)
        return true;

      for (int[] dir : dirsPion) {
        int nl = l + dir[0];
        int nc = c + dir[1];
        if (nl >= 0 && nl < dim && nc >= 0 && nc < dim && !visited[nl][nc]) {
          // check wall between current and neighbor
          boolean blocked = false;
          if (dir[0] == 1)
            blocked = tableMur[2 * l + 1][c] != 0;
          if (dir[0] == -1)
            blocked = tableMur[2 * l - 1][c] != 0;
          if (dir[1] == 1)
            blocked = tableMur[2 * l][c] != 0;
          if (dir[1] == -1)
            blocked = tableMur[2 * l][c - 1] != 0;

          if (!blocked) {
            visited[nl][nc] = true;
            queue.add(new int[] { nl, nc });
          }
        }
      }
    }
    return false;
  }
  
  // for can placeWall;
  private boolean heuristicBFSCanReach(int startL, int startC, int goalL) {
    boolean[][] visited = new boolean[dim][dim];
    PriorityQueue<PriorityPosition> queue = new PriorityQueue<>();
    queue.add(new PriorityPosition(startL, startC, Math.abs(goalL - startL)));
    visited[startL][startC] = true;

    while (!queue.isEmpty()) {
      PriorityPosition pos = queue.poll();
      int l = pos.l, c = pos.c;
      if (l == goalL)
        return true;

      for (int[] dir : dirsPion) {
        int nl = l + dir[0];
        int nc = c + dir[1];
        int h = Math.abs(goalL - l);
        if (nl >= 0 && nl < dim && nc >= 0 && nc < dim && !visited[nl][nc]) {
          // check wall between current and neighbor
          boolean blocked = false;
          if (dir[0] == 1)
            blocked = tableMur[2 * l + 1][c] != 0;
          if (dir[0] == -1)
            blocked = tableMur[2 * l - 1][c] != 0;
          if (dir[1] == 1)
            blocked = tableMur[2 * l][c] != 0;
          if (dir[1] == -1)
            blocked = tableMur[2 * l][c - 1] != 0;

          if (!blocked) {
            visited[nl][nc] = true;
            queue.add(new PriorityPosition(nl, nc, h));
          }
        }
      }
    }
    return false;
  }

  public boolean canPlaceWall(int ligne, int colonne) {
    if ((isJoueur1 && nbMursJ1 == 0) || (!isJoueur1 && nbMursJ2 == 0) || ligne < 0 || colonne < 0)
      return false;
    boolean validPosition = false;
    if (ligne % 2 == 0) {
      validPosition = (ligne + 2 < dim * 2 - 1 && colonne < dim && tableMur[ligne][colonne] == 0
          && tableMur[ligne + 2][colonne] == 0 && !(tableMur[ligne + 1][colonne] != 0
              && (colonne + 1 < dim && tableMur[ligne + 1][colonne + 1] != 0)));
    } else if (ligne % 2 == 1) {
      validPosition = (colonne + 1 < dim && tableMur[ligne][colonne] == 0 && tableMur[ligne][colonne + 1] == 0
          && !((ligne - 1 >= 0 && tableMur[ligne - 1][colonne] != 0)
              && (ligne + 1 < dim * 2 - 1 && tableMur[ligne + 1][colonne] != 0)));
    }
    if (!validPosition)
      return false;

    // place the wall to check (this might become dangerous idk)
    if (ligne % 2 == 0) {
      tableMur[ligne][colonne] = 1;
      tableMur[ligne + 2][colonne] = 1;
    } else {
      tableMur[ligne][colonne] = 1;
      tableMur[ligne][colonne + 1] = 1;
    }

    boolean j1PasBlocque = bfsCanReach(lJ1, cJ1, 0);
    boolean j2PasBlocque = bfsCanReach(lJ2, cJ2, dim - 1);

    // destroy ze wall (hell ye)
    if (ligne % 2 == 0) {
      tableMur[ligne][colonne] = 0;
      tableMur[ligne + 2][colonne] = 0;
    } else {
      tableMur[ligne][colonne] = 0;
      tableMur[ligne][colonne + 1] = 0;
    }

    return j1PasBlocque && j2PasBlocque;
  }

  public void placeWall(int ligne, int colonne) {
    if (ligne % 2 == 0) {
      this.tableMur[ligne][colonne] = isJoueur1 ? 1 : 2;

      this.tableMur[ligne + 2][colonne] = isJoueur1 ? 1 : 2;
    } else {

      this.tableMur[ligne][colonne] = isJoueur1 ? 1 : 2;

      this.tableMur[ligne][colonne + 1] = isJoueur1 ? 1 : 2;
    }
    if (isJoueur1) {
      nbMursJ1--;
    } else
      nbMursJ2--;

    this.isJoueur1 = !this.isJoueur1;
  }

  public boolean validTurn(Turn t) {
    if (t.isMove()) {
      return validMove(t.getLine(), t.getColumn());
    } else if (t.isWallPlacement()) {
      return canPlaceWall(t.getLine(), t.getColumn());
    }
    return false;
  };

  public void playTurn(Turn t) {
    undoStack.push(t);
    redoStack.clear();

    if (t.isMove()) {
      playMove(t.getLine(), t.getColumn());
    } else if (t.isWallPlacement()) {
      placeWall(t.getLine(), t.getColumn());
    }
  }

  // Play a turn without recording it into the undo/redo history
  public void playTurnWithoutHistory(Turn t) {
    if (t.isMove()) {
      playMove(t.getLine(), t.getColumn());
    } else if (t.isWallPlacement()) {
      placeWall(t.getLine(), t.getColumn());
    }
  }

  public List<Turn> getValidTurns() {
    List<Turn> validTurns = new ArrayList<>();
    
    //add valid moves
    int currLigne = isJoueur1 ? lJ1 : lJ2;
    int currCol = isJoueur1 ? cJ1 : cJ2;
    int joueurNum = isJoueur1 ? 1 : 2;
    List<Move> validMoves = getValidMovesHypothetical(currLigne, currCol, joueurNum);
    Iterator<Move> it = validMoves.iterator();
    while(it.hasNext())
    	validTurns.add(it.next());
    
    //add valid wall placements
    for (int i = 0; i < dim * 2 - 1; i++) {
      for (int j = 0; j < dim; j++) {
        WallPlacement w = new WallPlacement(i, j);
        if (validTurn(w))
          validTurns.add(w);
      }
    }
    return validTurns;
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

  public int getWallNbP1() {
    return nbMursJ1;
  }

  public int getWallNbP2() {
    return nbMursJ2;
  }

  public int getWhoseTurn() {
    if (isJoueur1)
      return 1;
    else
      return 2;
  }

  @Override
  public QuoridorModele clone() throws CloneNotSupportedException {
    QuoridorModele clone = (QuoridorModele) super.clone();

    clone.tableMur = new int[dim * 2 - 1][dim];
    for (int i = 0; i < this.tableMur.length; i++) {
      clone.tableMur[i] = this.tableMur[i].clone();
    }

    return clone;
  }

  public boolean canUndo() {
    return (!undoStack.isEmpty());
  }

  public boolean canRedo() {
    return (!redoStack.isEmpty());
  }

  public void undo() {
    if (undoStack.isEmpty())
      return;
    Turn t = undoStack.pop();
    redoStack.push(t);
    if (t.isWallPlacement()) {
      int ligne = t.getLine();
      int colonne = t.getColumn();
      if (ligne % 2 == 0) {
        this.tableMur[ligne][colonne] = 0;
        this.tableMur[ligne + 2][colonne] = 0;
      } else {
        this.tableMur[ligne][colonne] = 0;
        this.tableMur[ligne][colonne + 1] = 0;
      }
      if (isJoueur1)
        nbMursJ2++;
      else
        nbMursJ1++;
    } else if (t.isMove()) {
      int ligne = !isJoueur1 ? dim - 1 : 0;
      int colonne = dim / 2;
      for (int i = undoStack.size() - 2; i >= 0; i -= 2) {
        Turn previousMove = undoStack.get(i);
        if (previousMove.isMove()) {
          ligne = previousMove.getLine();
          colonne = previousMove.getColumn();
          break;
        }
      }
      if (isJoueur1) {
        lJ2 = ligne;
        cJ2 = colonne;
      } else {
        lJ1 = ligne;
        cJ1 = colonne;
      }
    }
    isJoueur1 = !isJoueur1;

  }

  public void redo() {
    if (redoStack.isEmpty())
      return;
    Turn T = redoStack.pop();
    if (T.isMove())
      playMove(T.getLine(), T.getColumn());
    else
      placeWall(T.getLine(), T.getColumn());
    undoStack.push(T);
  }

  public void save(String filename) {
    try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
      oos.writeObject(this);
      System.out.println("Game saved to " + filename);
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

  public static QuoridorModele load(String filename) {
    try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
      return (QuoridorModele) ois.readObject();
    } catch (IOException | ClassNotFoundException e) {
      e.printStackTrace();
      return null;
    }
  }

}
