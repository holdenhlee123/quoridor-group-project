package Controller;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import Global.State;
import Modele.QuoridorModele;
import Structures.BoardGeometry;
import Structures.WallPlacement;
import View.Game;
import View.TutorialState;

public class WallMouseController extends MouseAdapter {

	private Game game;
	private QuoridorModele modele;
	private WallPreview wallPreview;
	private BoardGeometry geo;


	public WallMouseController(Game game, WallPreview wallPreview) {
		this.game = game;
		this.wallPreview = wallPreview;
		game.addMouseMotionListener(this);
		game.addMouseListener(this);
		this.geo = new BoardGeometry(game.getcaseSize(), game.getWidth(), game.getHeight());
	}

	private void updateGeometryIfNeeded() {
		geo = new BoardGeometry(game.getcaseSize(), game.getWidth(), game.getHeight());
	}

	@Override
	public void mouseMoved(MouseEvent e) {
		if (!(game.getCurrentState() == State.BOARDGAME || (game.getCurrentState() == State.TUTORIAL && TutorialState.wallStage())) ) {
			wallPreview.hide();
			return;
		}
		updateGeometryIfNeeded();
		int mouseX = e.getX() - geo.boardX; // pos relativ with the board
		int mouseY = e.getY() - geo.boardY;

		int dim=0, boardPixel=0;
		if(modele != null){
			dim = modele.getDimension();
			boardPixel = dim * (geo.tileSize + geo.margin);
		}
		if (mouseX < 0 || mouseY < 0 || mouseX > boardPixel || mouseY > boardPixel) {
			wallPreview.hide();
			return;
		}

		// which cell and relative position inside it
		int[] coord = pixelToCell(e.getX(), e.getY());
		int col = coord[0];
		int row = coord[1];

		if(col!=-1 || row != -1){
			wallPreview.hide();
			return;
		}

		col = mouseX / (geo.tileSize + geo.margin);
		row = mouseY / (geo.tileSize + geo.margin);
		double relX = (double) (mouseX % (geo.tileSize + geo.margin)) / (geo.tileSize + geo.margin);
		double relY = (double) (mouseY % (geo.tileSize + geo.margin)) / (geo.tileSize + geo.margin);

		col = Math.min(col, dim - 1);
		row = Math.min(row, dim - 1);

		boolean nearVertical = relX < 0.25 || relX > 0.75;
		boolean nearHorizontal = relY < 0.25 || relY > 0.75;

		if (nearHorizontal && !nearVertical) {
			// horizontal wall -> odd ligne in tableMur
			int wallRow = (relY < 0.5) ? row : row + 1;
			int ligne = 2 * wallRow - 1;

			int wallCol = Math.max(0, Math.min(col, dim - 2));

			if (ligne >= 1 && ligne < dim * 2 - 1) {
				if(modele.canPlaceWall(ligne, wallCol)){
					wallPreview.update(ligne, wallCol, WallPreview.Orientation.HORIZONTAL, true);
				}else{
					wallPreview.update(ligne, wallCol, WallPreview.Orientation.HORIZONTAL, false);
				}
			} else {
				wallPreview.hide();
			}

		} else if (nearVertical && !nearHorizontal) {
			// vertical wall -> even ligne in tableMur
			int wallCol = (relX < 0.5) ? col - 1 : col;
			int ligne = 2 * row;

			wallCol = Math.max(0, Math.min(wallCol, dim - 1));

			if (ligne >= 0 && ligne < dim * 2 - 2) {
				if(modele.canPlaceWall(ligne, wallCol)){
					wallPreview.update(ligne, wallCol, WallPreview.Orientation.VERTICAL, true);
				}else{
					wallPreview.update(ligne, wallCol, WallPreview.Orientation.VERTICAL, false);
				}
			} else {
				wallPreview.hide();
			}

		} else if (nearVertical && nearHorizontal) { // between 4 tiles
			int wallRow = (relY < 0.5) ? row : row + 1;
			int ligne = 2 * wallRow - 1;

			int wallCol = Math.max(0, Math.min(col, dim - 2));

			if (ligne >= 1 && ligne < dim * 2 - 1) {
				if(modele.canPlaceWall(ligne, wallCol)){
					wallPreview.update(ligne, wallCol, WallPreview.Orientation.HORIZONTAL, true);
				}else{
					wallPreview.update(ligne, wallCol, WallPreview.Orientation.HORIZONTAL, false);
				}
			} else {
				wallPreview.hide();
			}
		}
		else {
			wallPreview.hide();
		}




		// System.err.println("col/row : ( "+ col + ", " + row + " )");
		// System.out.println("wallX: " + wallX + " (" + relX + ")");
		// System.out.println("wallY: " + wallY + " (" + relY + ")");
		// System.out.println("       -----------");
		game.repaint();
	}


	@Override
	public void mouseExited(MouseEvent e) {
		wallPreview.hide();
		game.repaint();
	}

	@Override
	public void mouseClicked(MouseEvent e) {
		if (modele != null) {
			if (wallPreview.getVisible()) {
				WallPlacement wall = new WallPlacement(wallPreview.getLine(), wallPreview.getCol());
				if (game.getCurrentState() == State.TUTORIAL && TutorialState.wallStage()){
					if ( wallPreview.getCol() ==4 && wallPreview.getLine()==3){
						modele.playTurn(new WallPlacement(wall.getLine(), wall.getColumn()));
						wallPreview.hide();
						game.repaint();
						TutorialState.nextStage();
					}
				}

				else if (modele.canPlaceWall(wall.getLine(), wall.getColumn()) && !modele.isCurrentPlayerAI()) {
					modele.playTurn(new WallPlacement(wall.getLine(), wall.getColumn()));
					wallPreview.hide();
					game.doAITurnIfNeeded();
					game.repaint();
				}
			}
		}
	}


	public void set_modele(QuoridorModele mod) {
		this.modele = mod;
	}

	private int[] pixelToCell(int px, int py) {
		if (modele == null) {
			return null;
		}
		int tileY, tileX;

		int dim = modele.getDimension();
		for (int row = 0; row < dim; row++) {
			tileY = geo.boardY + getTilePixel(row);
			if (py < tileY || py >= tileY + geo.tileSize) {
				continue;
			}

			for (int col = 0; col < dim; col++) {
				tileX = geo.boardX + getTilePixel(col);
				if (px >= tileX && px < tileX + geo.tileSize) {
					return new int[] { row, col };
				}
			}
		}

		return new int[] { -1, -1 };
	}

	private int getTilePixel(int index) {
		return ((index + 1) * geo.boardSize) / geo.GRID_DIVISOR
				+ (index * (geo.TILE_RATIO * geo.boardSize)) / geo.GRID_DIVISOR;
	}


}
