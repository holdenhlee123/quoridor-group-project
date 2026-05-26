package AI;

import java.util.ArrayList;
import java.util.List;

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
    int[][] graph = new int[73][73];
    List<int[]> cutEdges;
    if(player == 2){
      for (int l = 0; l < 8; l++) {
        //pour joueur 2, ligne 8 est la destination
        for (int c = 0; c < 9; c++) {
          List<Move> validMoves = state.getValidMovesHypothetical(l,c,player);
          for (Move move : validMoves) {
            int from = l * 9 + c;
            int to;
            if(move.getLine() == 8){
              to = 72;
            }else{
              to = move.getLine() * 9 + move.getColumn();
            }
            graph[from][to] = 1; // capacity of 1 for each edge
          }
        }
      }
      for (int c = 0; c < 9; c++) {
        graph[72][c] = 0;
      }
      cutEdges = Graph.minCut(graph, Math.min(state.getLineP2()*9 + state.getColumnP2(), 72), 72);
    } else {
      for (int l = 1; l < 9; l++) {
        for (int c = 0; c < 9; c++) {
          List<Move> validMoves = state.getValidMovesHypothetical(l,c,player);
          for (Move move : validMoves) {
            int from = (l-1) * 9 + c + 1;
            int to;
            if(move.getLine() == 0){
              to = 0;
            }else{
              to = (move.getLine()-1) * 9 + move.getColumn() +1;
            }
            graph[from][to] = 1; // capacity of 1 for each edge
          }
        }
      }
      for (int c = 0; c < 9; c++) {
        graph[0][c] = 0;
      }
      cutEdges = Graph.minCut(graph, Math.max((state.getLineP1()-1)*9 + state.getColumnP1() + 1, 0), 0);
    }
    return findWalls(state, cutEdges, player);
  }
  
  private static List<WallPlacement> findWalls(QuoridorModele state,List<int[]> cutEdges, int player){
    List<WallPlacement> result = new ArrayList<>();
    for (int[] edge : cutEdges) {
      int from = edge[0];
      int to = edge[1];
      if(player == 2 && to == 72) {
        int column = from % 9;
        if(state.canPlaceWall(15, column)){
          result.add(new WallPlacement(15, column));
        }
        if(state.canPlaceWall(15, column-1)){
          result.add(new WallPlacement(15, Math.max(column-1, 0)));
        }
      } else if(player == 1 && to == 0) {
        int column = from % 9;
        if(state.canPlaceWall(1, column)){
          result.add(new WallPlacement(1, column));
        }
        if(state.canPlaceWall(1, column-1)){
          result.add(new WallPlacement(1, Math.max(column-1, 0)));
        }
      } else {
        int lineFrom = from / 9;
        int columnFrom = from % 9;
        int lineTo = to / 9;
        int columnTo = to % 9;
        if (lineFrom == lineTo) {
          if(state.canPlaceWall(2*lineFrom, Math.min(columnFrom, columnTo))){
            result.add(new WallPlacement(2*lineFrom, Math.min(columnFrom, columnTo)));
          }
          if(state.canPlaceWall(Math.max(2*lineFrom-2, 0), Math.min(columnFrom, columnTo))){
            result.add(new WallPlacement(Math.max(2*lineFrom-2, 0), Math.min(columnFrom, columnTo)));
          }
        } else {
          if(state.canPlaceWall(2*Math.min(lineFrom, lineTo)+1, columnFrom)){
            result.add(new WallPlacement(2*Math.min(lineFrom, lineTo)+1, columnFrom));
          }
          if(state.canPlaceWall(2*Math.min(lineFrom, lineTo)+1, columnFrom+1)){
            result.add(new WallPlacement(2*Math.min(lineFrom, lineTo), Math.min(columnFrom+1, 8)));
          }
        }
      }
    }
    return result;
  }
}





