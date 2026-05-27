package Modele;

import java.util.*;

import AI.Estimator;
import AI.Pathfinder;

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
  private boolean forbiddenWallsP1[][];
  private boolean forbiddenWallsP2[][];
  private boolean p1IsAI = false, p2isAI = false;

  private Turn lastTurn=null;

  private static final Random rand = new Random(67);

  private static final long[][] P1_POSITION_HASH = new long[9][9];
  private static final long[][] P2_POSITION_HASH = new long[9][9];

  private static final long[] P1_WALL_COUNT_HASH = new long[11];
  private static final long[] P2_WALL_COUNT_HASH = new long[11];

  private static final long[][] WALL_HASH = new long[17][9];

  private static final long ACTIVE_PLAYER_HASH = rand.nextLong();

  public QuoridorModele() {
    tableMur = new int[17][9];
    nbMursJ1 = 10;
    nbMursJ2 = 10;
    dim = 9;
    lJ1 = 8;
    cJ1 = 4;
    lJ2 = 0;
    cJ2 = 4;
    forbiddenWallsP1 = new boolean[17][9];
    forbiddenWallsP2 = new boolean[17][9];

    for (int i = 1; i < 17; i = i + 2) {
      forbiddenWallsP1[i][4] = true;
      forbiddenWallsP2[i][4] = true;
    }
  }

static {
  for(int i = 0; i < 9; i++) {
        for(int j = 0; j < 9; j++) {
            P1_POSITION_HASH[i][j] = rand.nextLong();
            P2_POSITION_HASH[i][j] = rand.nextLong();
        }
    }

    for(int i = 0; i < 17; i++) {
        for(int j = 0; j < 9; j++) {
            WALL_HASH[i][j] = rand.nextLong();
        }
    }

    for(int i = 0; i <= 10; i++) {
        P1_WALL_COUNT_HASH[i] = rand.nextLong();
        P2_WALL_COUNT_HASH[i] = rand.nextLong();
    }
}

  public QuoridorModele(boolean isP1AI, boolean isP2AI) {
    tableMur = new int[17][9];
    nbMursJ1 = 10;
    nbMursJ2 = 10;
    dim = 9;
    lJ1 = 8;
    cJ1 = 4;
    lJ2 = 0;
    cJ2 = 4;
    forbiddenWallsP1 = new boolean[17][9];
    forbiddenWallsP2 = new boolean[17][9];
    p1IsAI = isP1AI;
    p2isAI = isP2AI;
    Random r = new Random();
    this.isJoueur1 = r.nextBoolean();

    for (int i = 1; i < 17; i = i + 2) {
      forbiddenWallsP1[i][4] = true;
      forbiddenWallsP2[i][4] = true;
    }
  }

static {
  for(int i = 0; i < 9; i++) {
        for(int j = 0; j < 9; j++) {
            P1_POSITION_HASH[i][j] = rand.nextLong();
            P2_POSITION_HASH[i][j] = rand.nextLong();
        }
    }

    for(int i = 0; i < 17; i++) {
        for(int j = 0; j < 9; j++) {
            WALL_HASH[i][j] = rand.nextLong();
        }
    }

    for(int i = 0; i <= 10; i++) {
        P1_WALL_COUNT_HASH[i] = rand.nextLong();
        P2_WALL_COUNT_HASH[i] = rand.nextLong();
    }
}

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
        if ((colonneDep + 2 >= dim || tableMur[2 * ligneDep][colonneDep + 1] != 0) && oppRight) {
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
        if ((colonneDep + 2 >= dim || tableMur[2 * ligneDep][colonneDep + 1] != 0) && oppRight) {
          return tableMur[2 * ligneDep - 1][colonneDep + 1] == 0 && (tableMur[2 * ligneDep][colonneDep] == 0);
        } else if ((2 * ligneDep - 3 < 0 || tableMur[2 * ligneDep - 3][colonneDep] != 0) && oppUp) {
          return tableMur[2 * ligneDep - 2][colonneDep] == 0 && (tableMur[2 * ligneDep - 1][colonneDep] == 0);
        }
      }
    } catch (Exception e) {
      return false;
    }
    return false;
  }


  public List<Move> getValidMoves() {
    int ligneDep = isJoueur1 ? lJ1 : lJ2;
    int colonneDep = isJoueur1 ? cJ1 : cJ2;
    int joueurNum = isJoueur1 ? 1 : 2;
    return getValidMovesHypothetical(ligneDep, colonneDep, joueurNum);
  }

  // From a given line and column (and player), return all moves that the player
  // could hypothetically do from that position
  public List<Move> getValidMovesHypothetical(int ligneDep, int colonneDep, int joueurNum) {
    List<Move> validMoves = new ArrayList<>();
    for (int i = 0; i < dim * 2 - 1; i++) {
      for (int j = 0; j < dim; j++) {
        if (validMoveHypothetical(i, j, ligneDep, colonneDep, joueurNum))
          validMoves.add(new Move(i, j));
      }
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
    updateForbiddenWalls(isJoueur1, isJoueur1 ? lJ1 : lJ2, isJoueur1 ? cJ1 : cJ2);
    this.isJoueur1 = !this.isJoueur1;
  }

  private void updateForbiddenWalls(boolean isItP1, int ligneDep, int colonneDep) {
    // Determine goal row and which forbidden table to update
    int goalRow = isItP1 ? 0 : dim - 1;
    boolean[][] forbiddenWalls = isItP1 ? forbiddenWallsP1 : forbiddenWallsP2;

    // Reset forbidden walls table
    for (int i = 0; i < dim * 2 - 1; i++)
      for (int j = 0; j < dim; j++)
        forbiddenWalls[i][j] = false;

    // BFS to find shortest path (parent tracking)
    int[][] parent = new int[dim * dim][2];
    for (int[] row : parent)
      Arrays.fill(row, -1);

    Queue<int[]> queue = new LinkedList<>();
    boolean[][] visited = new boolean[dim][dim];

    queue.add(new int[] { ligneDep, colonneDep });
    visited[ligneDep][colonneDep] = true;
    parent[ligneDep * dim + colonneDep] = new int[] { ligneDep, colonneDep }; // root points to itself

    boolean found = false;
    int[] goalCell = null;

    outer: while (!queue.isEmpty()) {
      int[] pos = queue.poll();
      int l = pos[0], c = pos[1];

      if (l == goalRow) {
        found = true;
        goalCell = pos;
        break outer;
      }

      for (int[] dir : dirsPion) {
        int nl = l + dir[0];
        int nc = c + dir[1];
        if (nl < 0 || nl >= dim || nc < 0 || nc >= dim)
          continue;
        if (visited[nl][nc])
          continue;

        // Check wall blocking this edge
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
          parent[nl * dim + nc] = new int[] { l, c };
          queue.add(new int[] { nl, nc });
        }
      }
    }
    if (!found)
      return; // RIP he's stuck (WE SHOULD NOT BE ABLE TO REACH HERE)

    // Reconstruct path and mark forbidden walls along each edge
    int[] cur = goalCell;
    while (true) {
      int[] par = parent[cur[0] * dim + cur[1]];
      if (par[0] == cur[0] && par[1] == cur[1])
        break; // reached root

      int l = par[0], c = par[1];
      int nl = cur[0], nc = cur[1];
      int dL = nl - l;
      int dC = nc - c;

      // For each edge on the path, mark all wall placements that would block it
      if (dL == 1) {
        int wallRow = 2 * l + 1;
        forbiddenWalls[wallRow][c] = true;

      } else if (dL == -1) {
        int wallRow = 2 * l - 1;
        forbiddenWalls[wallRow][c] = true;

      } else if (dC == 1) {
        int wallCol = c;
        forbiddenWalls[2 * l][wallCol] = true;

      } else if (dC == -1) {
        int wallCol = c - 1;
        forbiddenWalls[2 * l][wallCol] = true;
      }
      cur = par;
    }
    // System.err.println("FORBIDEN WALLS UPUDATED");
  }

  // alt for heuristicBFSCanReach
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

  public boolean canPlaceWall(int ligne, int colonne) {
    if ((isJoueur1 && nbMursJ1 == 0) || (!isJoueur1 && nbMursJ2 == 0) || ligne < 0 || colonne < 0
        || ligne >= dim * 2 - 2 || colonne >= dim - 1)
      return false;
    boolean validPosition = false;
    if (ligne % 2 == 0) {
      validPosition = (tableMur[ligne][colonne] == 0 && tableMur[ligne + 2][colonne] == 0
          && (tableMur[ligne + 1][colonne] * tableMur[ligne + 1][colonne + 1] == 0
              || tableMur[ligne + 1][colonne] < tableMur[ligne + 1][colonne + 1]));
    } else if (ligne % 2 == 1) {
      validPosition = (tableMur[ligne][colonne] == 0 && tableMur[ligne][colonne + 1] == 0
          && ((ligne - 1 < 0 || tableMur[ligne - 1][colonne] * tableMur[ligne + 1][colonne] == 0
              || tableMur[ligne - 1][colonne] < tableMur[ligne + 1][colonne])));
    }
    if (!validPosition)
      return false;

    if (ligne % 2 == 0 && !forbiddenWallsP1[ligne][colonne] && !forbiddenWallsP1[ligne + 2][colonne]
        && !forbiddenWallsP2[ligne][colonne] && !forbiddenWallsP2[ligne + 2][colonne])
      return true;
    if (ligne % 2 != 0 && !forbiddenWallsP1[ligne][colonne] && !forbiddenWallsP1[ligne][colonne + 1]
        && !forbiddenWallsP2[ligne][colonne] && !forbiddenWallsP2[ligne][colonne + 1])
      return true;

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

    // remove wall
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
      this.tableMur[ligne + 2][colonne] = isJoueur1 ? -1 : -2;

      if (forbiddenWallsP1[ligne][colonne] || forbiddenWallsP1[ligne + 2][colonne])
        updateForbiddenWalls(true, lJ1, cJ1);
      if (forbiddenWallsP2[ligne][colonne] || forbiddenWallsP2[ligne + 2][colonne])
        updateForbiddenWalls(false, lJ2, cJ2);
    } else {
      this.tableMur[ligne][colonne] = isJoueur1 ? 1 : 2;
      this.tableMur[ligne][colonne + 1] = isJoueur1 ? -1 : -2;

      if (forbiddenWallsP1[ligne][colonne] || forbiddenWallsP1[ligne][colonne + 1])
        updateForbiddenWalls(true, lJ1, cJ1);
      if (forbiddenWallsP2[ligne][colonne] || forbiddenWallsP2[ligne][colonne + 1])
        updateForbiddenWalls(false, lJ2, cJ2);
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
      lastTurn = new Move(getLineActivePlayer(), getColummActivePlayer());
      lastTurn = new Move(getLineActivePlayer(), getColummActivePlayer());
      playMove(t.getLine(), t.getColumn());
    } else if (t.isWallPlacement()) {
      lastTurn = t;
      lastTurn = t;
      placeWall(t.getLine(), t.getColumn());
    }
    // getValidTurnsOnPath();
  }

  public List<Turn> getValidTurns() {
    List<Turn> validTurns = new ArrayList<>();

    // add valid moves
    int currLigne = isJoueur1 ? lJ1 : lJ2;
    int currCol = isJoueur1 ? cJ1 : cJ2;
    int joueurNum = isJoueur1 ? 1 : 2;
    List<Move> validMoves = getValidMovesHypothetical(currLigne, currCol, joueurNum);
    Iterator<Move> it = validMoves.iterator();
    while (it.hasNext())
      validTurns.add(it.next());

    // add valid wall placements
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

  public int getLineActivePlayer() {
    return isJoueur1 ? lJ1 : lJ2;
  }

  public int getColummActivePlayer() {
    return isJoueur1 ? cJ1 : cJ2;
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

  public Turn get_lastTurn(){
    return lastTurn;
  }

  @SuppressWarnings("unchecked")
  @Override
  public QuoridorModele clone() throws CloneNotSupportedException {
    QuoridorModele clone = (QuoridorModele) super.clone();

    clone.undoStack = (Stack<Turn>) this.undoStack.clone();
    clone.redoStack = (Stack<Turn>) this.redoStack.clone();

    clone.tableMur = new int[dim * 2 - 1][dim];
    clone.forbiddenWallsP1 = new boolean[dim * 2 - 1][dim];
    clone.forbiddenWallsP2 = new boolean[dim * 2 - 1][dim];
    for (int i = 0; i < this.tableMur.length; i++) {
      clone.tableMur[i] = this.tableMur[i].clone();
      clone.forbiddenWallsP1[i] = this.forbiddenWallsP1[i].clone();
      clone.forbiddenWallsP2[i] = this.forbiddenWallsP2[i].clone();
    }


    return clone;
  }

  public boolean canUndo() {
    return !(undoStack.isEmpty() || (isJoueur1 && p1IsAI) || (!isJoueur1 && p2isAI));
  }

  public boolean canRedo() {
    return !(redoStack.isEmpty() || (isJoueur1 && p1IsAI) || (!isJoueur1 && p2isAI));
  }

  public void undoSingular() {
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
    updateForbiddenWalls(true, lJ1, cJ1);
    updateForbiddenWalls(false, lJ2, cJ2);
    updateForbiddenWalls(true, lJ1, cJ1);
    updateForbiddenWalls(false, lJ2, cJ2);
    isJoueur1 = !isJoueur1;

  }

  public void redoSingular() {
    if (redoStack.isEmpty())
      return;
    Turn T = redoStack.pop();
    if (T.isMove())
      playMove(T.getLine(), T.getColumn());
    else
      placeWall(T.getLine(), T.getColumn());
    undoStack.push(T);
  }

  // In Human-vs-AI, undo two times
  public void undo() {
    if ((isJoueur1 && p2isAI) || (!isJoueur1 && p1IsAI)) {
      undoSingular();
      undoSingular();
    } else
      undoSingular();
  }

  // In Human-vs-AI, redo two times
  public void redo() {
    if ((isJoueur1 && p2isAI) || (!isJoueur1 && p1IsAI)) {
      redoSingular();
      redoSingular();
    } else
      redoSingular();
  }

  public void clear_lastTurn(){
    this.lastTurn = null;
  }


  //same as getValidTurns but we delete some useless wall that are not near the players
  public List<Turn> get_AroundValidTurns(int line, int row){
    List<Turn> validTurns = new ArrayList<>();


    for (int i = 0; i < dim * 2 - 1; i++) {
      for (int j = 0; j < dim; j++) {
        if(i <= line*2+1 && i >= line*2-1 && j >= row-1 && j <= row+1){
          WallPlacement w = new WallPlacement(i, j);
          if (validTurn(w)){
            validTurns.add(w);
          }
        }
      }
    }
    return validTurns;
  }

  public int hash_state() {
      int hash = 0;

      if(isJoueur1) {
          hash ^= ACTIVE_PLAYER_HASH;
      }
      hash ^= P1_POSITION_HASH[lJ1][cJ1];
      hash ^= P2_POSITION_HASH[lJ2][cJ2];

      hash ^= P1_WALL_COUNT_HASH[nbMursJ1];
      hash ^= P2_WALL_COUNT_HASH[nbMursJ2];

      for(int i = 0; i < tableMur.length; i++) {
          for(int j = 0; j < tableMur[0].length; j++) {
              if(tableMur[i][j] != 0) {
                  hash ^= WALL_HASH[i][j];
              }
          }
      }
      return hash;
  }

  public Set<Turn> getValidTurnsOnPath(){
    HashSet<Turn> validTurns = new HashSet<Turn>();

    // add valid moves
    int currLigne = isJoueur1 ? lJ1 : lJ2;
    int currCol = isJoueur1 ? cJ1 : cJ2;
    int joueurNum = isJoueur1 ? 1 : 2;
    List<Move> validMoves = getValidMovesHypothetical(currLigne, currCol, joueurNum);
    Iterator<Move> it = validMoves.iterator();
    while (it.hasNext())
      validTurns.add(it.next());

    List<Move> path = Pathfinder.getPath(this, 1);
    it = path.iterator();
    Move move;
    List<Turn> aroundTurns;
    while(it.hasNext()){
      move = it.next();
      aroundTurns = get_AroundValidTurns(move.getLine(), move.getColumn());
      validTurns.addAll(aroundTurns);
    }
    return validTurns;
  }

/*
	public List<Move> getPath(int player) {
		List<Move> path = new ArrayList<>();
		int[][] tab_d = Estimator.Dijkstra(this, player);

		int l = (player==1 ? getLineP1() : getLineP2());
		int c = (player==1 ? getColumnP1() : getColumnP2());

		path.add(new Move(l, c));

		int[][] directions = {
			{-1, 0},
			{1, 0},
			{0, -1},
			{0, 1}
		};


		while (tab_d[l][c] != 0) {
			tab_d = Estimator.Dijkstra(this, player);
			boolean found = false;

			for (int[] dir : directions) {
				int nl = l + dir[0];
				int nc = c + dir[1];

				if (nl < 0 || nl >= dim ||
					nc < 0 || nc >= dim) {
					continue;
				}

				if ((tab_d[nl][nc] < tab_d[l][c] && validMoveHypotheticalIgnoring(nl, nc, l, c, player))
            || tab_d[nl][nc] > 100) {

          l = nl;
					c = nc;
					path.add(new Move(l, c));
					found = true;
					break;
				}
			}
			if (!found) {
				return new ArrayList<>();
			}
		}
		return path;
	}
*/

  public boolean validMoveHypotheticalIgnoring(int ligneDes, int colonneDes, int ligneDep, int colonneDep, int joueurNum) {
      // Get opponent's current position
      int oppLigne, oppCol;
      if (joueurNum == 1) {
        oppLigne = lJ2;
        oppCol = cJ2;
      } else {
        oppLigne = lJ1;
        oppCol = cJ1;
      }

      if (ligneDes < 0 || colonneDes < 0 || ligneDes >= dim || colonneDes >= dim)
        return false;

      if (ligneDes == oppLigne && colonneDes == oppCol)
        return true;

      int dL = ligneDes - ligneDep;
      int dC = colonneDes - colonneDep;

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

      else{
        return false;
      }
    }

	public boolean get_p1IsAI(){
		return p1IsAI;
	}
	public boolean get_p2IsAi(){
		return p2isAI;
	}
	public boolean isCurrentPlayerAI(){
		return getActivePlayer()==1 ? p1IsAI : p2isAI;
	}
}
