package AI;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import Modele.QuoridorModele;
import Structures.Move;
import Structures.WallPlacement;

public class Outil {
  public static int getLogicalDepth(int width, int time_limit) {
      return (int) Math.floor(customLog(width, 50*time_limit));//95?
  }

  private static double customLog(double base, double logNumber) {
      return Math.log(logNumber) / (Math.log(base));
  }

  public static List<WallPlacement> getWallsOnCut(QuoridorModele state, int player){
    int[][] graph = new int[81][81];
    for (int i = 0; i < 81; i++) {
      for (int j = 0; j < 81; j++) {
        graph[i][j] = 0;
      }
    }
    int[] source = new int[1], target = new int[9];
    if(player == 2){
      source[0] = state.getLineP2()*9 + state.getColumnP2();
      for (int i = 0; i < 9; i++) {
        target[i] = 72 + i;
      }
      for (int l = 0; l < 8; l++) {
        //pour joueur 2, ligne 8 est la destination
        for (int c = 0; c < 9; c++) {
          List<Move> validMoves = state.getValidMovesHypothetical(l,c,player);
          for (Move move : validMoves) {
            int from = l * 9 + c;
            int to = move.getLine() * 9 + move.getColumn();
            graph[from][to] = 1; // capacity of 1 for each edge
          }
        }
      }
    } else {
      for (int i = 0; i < 9; i++) {
        target[i] = i;
      }
      for (int l = 1; l < 9; l++) {
        for (int c = 0; c < 9; c++) {
          List<Move> validMoves = state.getValidMovesHypothetical(l,c,player);
          for (Move move : validMoves) {
            int from = l * 9 + c;
            int to = move.getLine() * 9 + move.getColumn();
            graph[from][to] = 1; // capacity of 1 for each edge
          }
        }
      }
    }
    
    List<int[]> mincut0 = Graph.minCut(graph, source, target);
    Set<Integer> temp = new HashSet<>();
    for (int i = 0; i < mincut0.size(); i++) {
      temp.add(mincut0.get(i)[0]);
    }
    int target2[] = new int[temp.size()];
    int c=0;
    for (int t : temp){
      target2[c] = t;
      c++;
    }
    temp.clear();
    for (int i = 0; i < mincut0.size(); i++) {
      temp.add(mincut0.get(i)[1]);
    }
    int source2[] = new int[temp.size()];
    c=0;
    for (int t : temp){
      source2[c] = t;
      c++;
    }
    List<int[]> mincut1 = Graph.minCut(graph, source, target2);
    List<int[]> mincut2 = Graph.minCut(graph, source2, target);
    List<int[]> mincut = new ArrayList<>();
    mincut.addAll(mincut0);
    mincut.addAll(mincut1);
    mincut.addAll(mincut2);
    return findWalls(state, mincut, player);
  }
  
  private static List<WallPlacement> findWalls(QuoridorModele state,List<int[]> Edges, int player){
    Set<WallPlacement> options = new HashSet<>();
    List<WallPlacement> result = new ArrayList<>();
    for (int[] edge : Edges) {
      int from = edge[0];
      int to = edge[1];
      int fromRow = from / 9;
      int fromCol = from % 9;
      int toRow = to / 9;
      int toCol = to % 9;
      int temp;
      if (fromRow == toRow) { // horizontal move
        if(fromCol < toCol) {
          temp = fromCol;
        } else {
          temp = toCol;
        }
        options.add(new WallPlacement(fromRow * 2 - 2, temp));
        options.add(new WallPlacement(fromRow * 2, temp));
        options.add(new WallPlacement(fromRow * 2 - 1, temp));
        options.add(new WallPlacement(fromRow * 2 + 1, temp));
      } else if (fromCol == toCol) { // vertical move
        if(fromRow < toRow) {
          temp = fromRow;
        } else {
          temp = toRow;
        }
        options.add(new WallPlacement(temp * 2, fromCol));
        options.add(new WallPlacement(temp * 2, fromCol - 1));
        options.add(new WallPlacement(temp * 2 + 2, fromCol));
        options.add(new WallPlacement(temp * 2 + 2, fromCol - 1));
      }else{
        options.add(new WallPlacement(Math.min(fromRow,toRow) * 2, Math.min(fromCol,toCol)));
        options.add(new WallPlacement(Math.min(fromRow,toRow) * 2 + 1, Math.min(fromCol,toCol)));
      }
    }
    for (WallPlacement option : options) {
      if (state.canPlaceWall(option.getLine(), option.getColumn())) {
        result.add(option);
      }
    }
    return result;
  }
}





