package Controller;

import Modele.QuoridorModele;
import Structures.*;
import View.Game;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import Global.State;

public class WallMouseController extends MouseAdapter {

    private Game game;
    private QuoridorModele modele;
    private WallPreview wallPreview;

    private int boardX, boardY, cellSize=1;

    public WallMouseController(Game game, WallPreview wallPreview) {
        this.game = game;
        this.wallPreview = wallPreview;
        game.addMouseMotionListener(this);
        game.addMouseListener(this);
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        if(game.getCurrentState() != State.BOARDGAME){
            wallPreview.hide();
            return;
        }
        updateGeometry();
        
        int mouseX = e.getX() - boardX; //pos relativ with the board
        int mouseY = e.getY() - boardY;

        int dim = modele.getDimension();
        int boardPixel = dim * cellSize;

        if (mouseX < 0 || mouseY < 0 || mouseX > boardPixel || mouseY > boardPixel) {
            wallPreview.hide();
            game.repaint();
            return;
        }

        // which cell and relative position inside it
        int col = mouseX / cellSize;
        int row = mouseY / cellSize;
        double relX = (double)(mouseX % cellSize) / cellSize;
        double relY = (double)(mouseY % cellSize) / cellSize;

        col = Math.min(col, dim - 1);
        row = Math.min(row, dim - 1);

        boolean nearVertical = relX < 0.25 || relX > 0.75;
        boolean nearHorizontal = relY < 0.25 || relY > 0.75;

        if (nearHorizontal && !nearVertical) {
            // horizontal wall -> odd ligne in tableMur
            int wallRow = (relY < 0.5) ? row : row + 1;
            int ligne = 2 * wallRow - 1;

            int wallCol = Math.max(0, Math.min(col, dim - 2));

            if (ligne >= 1 && ligne < dim * 2 - 1
                    && modele.canPlaceWall(ligne, wallCol)) {
                wallPreview.update(ligne, wallCol, WallPreview.Orientation.HORIZONTAL);
            } else {
                wallPreview.hide();
            }

        } else if (nearVertical && !nearHorizontal) {
            // vertical wall -> even ligne in tableMur
            int wallCol = (relX < 0.5) ? col-1 : col;
            int ligne = 2 * row;

            wallCol = Math.max(0, Math.min(wallCol, dim - 1));


         if (ligne >= 0 && ligne < dim * 2 - 2
                    && modele.canPlaceWall(ligne, wallCol)){
                wallPreview.update(ligne, wallCol, WallPreview.Orientation.VERTICAL);
            } else {
                wallPreview.hide();
            }

        } else {
            wallPreview.hide();
        }

        game.repaint();
    }

    private void updateGeometry() {
        int case_size = game.getcaseSize();
        int board_width = case_size * 21;
        int marginWidth = board_width / 37;
        int tileWidth = marginWidth * 3;

        this.cellSize = tileWidth + marginWidth;
        this.boardX = (game.getWidth()  / 2) - (board_width / 5) + marginWidth;
        this.boardY = case_size / 2 + marginWidth;
    }

    public void updateGeometry(int boardX, int boardY, int cellSize) {
        int case_size = game.getcaseSize();
        int board_width = case_size * 21;
        int marginWidth = board_width / 37;
        int tileWidth = marginWidth * 3;
        this.boardX = boardX;
        this.boardY = boardY;
        this.cellSize = tileWidth + marginWidth;
    }


    @Override
    public void mouseExited(MouseEvent e) {
        wallPreview.hide();
        game.repaint();
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if(modele != null){
            if (wallPreview.getVisible()){
            
                System.out.println("Trying to place wall: ligne=" + wallPreview.getLine() 
                    + " col=" + wallPreview.getCol());
                if (modele.canPlaceWall(wallPreview.getLine(), wallPreview.getCol())) {
                    System.out.println("Wall placed OK");
                } else {
                    System.out.println("NOT HERE !");
                }

                WallPlacement wall = new WallPlacement(wallPreview.getLine(), wallPreview.getCol());
                if (modele.canPlaceWall(wall.getLine(), wall.getColumn())) {
                    modele.playTurn(new WallPlacement(wall.getLine(), wall.getColumn()) );
                    wallPreview.hide();
                    game.repaint();
                }
            } else {
                int mouseX = e.getX() - boardX; //pos relativ with the board
                int mouseY = e.getY() - boardY;
                int col = mouseX / cellSize;
                int row = mouseY / cellSize;
                int colP, rowP;

                if(modele.getWhoseTurn()==1){
                    colP = modele.getColumnP1();
                    rowP = modele.getLineP1();
                }else{
                    colP = modele.getColumnP2();
                    rowP = modele.getLineP2();
                }
                if(row == rowP && col == colP && !wallPreview.getPlayerVisible()){
                    wallPreview.setPlayerPreview(true);
                } else if(row == rowP && col == colP && wallPreview.getPlayerVisible()){
                    wallPreview.setPlayerPreview(false);
                }

                Move m = new Move(row, col);
                if (modele.validTurn(m))
                    modele.playTurn(m);
            }
        }
    }

    public void set_modele(QuoridorModele mod){
        this.modele = mod;
    }
}