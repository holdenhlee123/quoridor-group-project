package Controller;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import Global.State;
import Modele.QuoridorModele;
import Structures.BoardGeometry;
import Structures.Move;
import View.Game;
import View.GameBoard_State;
import Global.State;
import AI.AI;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import View.TutorialState;

public class PawnMouseController extends MouseAdapter {

	private final Game game;
	private QuoridorModele modele;
	private GameBoard_State gameBoard;

	private boolean isDragging = false;
	private int dragPixelX, dragPixelY;
	private int hoveredLine, hoveredCol;
	private int pawnLine, pawnCol;

	private BoardGeometry geo;

	public PawnMouseController(Game game) {
		this.game = game;
		game.addMouseListener(this);
		game.addMouseMotionListener(this);
	this.gameBoard = game.get_GameBoard();
		updateGeometry();
	}

	private void updateGeometry() {
		geo = new BoardGeometry(game.getcaseSize(), game.getWidth(), game.getHeight());
	}

	public void set_modele(QuoridorModele modele) {
		this.modele = modele;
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

		return null;
	}

	private int getTilePixel(int index) {
		return ((index + 1) * geo.boardSize) / geo.GRID_DIVISOR
				+ (index * (geo.TILE_RATIO * geo.boardSize)) / geo.GRID_DIVISOR;
	}

	private boolean isNearPawn(int mouseX, int mouseY, int pawnLine, int pawnCol) {
		int tileX = geo.boardX + getTilePixel(pawnCol);
		int tileY = geo.boardY + getTilePixel(pawnLine);

		return mouseX >= tileX && mouseX < tileX + geo.tileSize
				&& mouseY >= tileY && mouseY < tileY + geo.tileSize;
	}

		@Override
		public void mousePressed(MouseEvent e) {
				if (modele == null || !(game.getCurrentState() == State.BOARDGAME || (game.getCurrentState() == State.TUTORIAL && (TutorialState.moveStage()||TutorialState.jumpStage()
				||TutorialState.jumpStageAfter()))) ) return;

				updateGeometry();

				int activePlayer = modele.getActivePlayer();
				pawnLine = (activePlayer == 1) ? modele.getLineP1() : modele.getLineP2();
				pawnCol  = (activePlayer == 1) ? modele.getColumnP1() : modele.getColumnP2();

				int[] cell = pixelToCell(e.getX(), e.getY());
				Move m = null;
				if(cell!=null) {m = new Move(cell[0], cell[1]);}

				if (isNearPawn(e.getX(), e.getY(), pawnLine, pawnCol)) {
					isDragging = true;
					dragPixelX = e.getX();
					dragPixelY = e.getY();
					if (cell != null) {
						hoveredLine = cell[0];
						hoveredCol  = cell[1];
					}
					game.repaint();
				}
				if (m != null && modele.validTurn(m) && !modele.isCurrentPlayerAI()){
					if (game.getCurrentState() == State.TUTORIAL && (TutorialState.moveStage()||TutorialState.jumpStage() || TutorialState.jumpStageAfter())){
						if( (TutorialState.jumpStage() && (m.getColumn()!=4 || m.getLine()!=3)) ||
						(TutorialState.jumpStageAfter() && (m.getColumn()!=5 || m.getLine()!=2)) ){
							isDragging = false;
							return;
						}
						TutorialState.nextStage();
					}
					modele.playTurn(m);
					gameBoard.set_ClickPlayerPreview(false);
					game.doAITurnIfNeeded();
				}
		}


	@Override
	public void mouseDragged(MouseEvent e) {
		if (!isDragging || modele == null)
			return;

		updateGeometry();
		dragPixelX = e.getX();
		dragPixelY = e.getY();

		int[] cell = pixelToCell(e.getX(), e.getY());
		if (cell != null) {
			if(modele.validMove(cell[0], cell[1])){
				hoveredLine = cell[0];
				hoveredCol = cell[1];
			}
		}
		game.repaint();
	}

	@Override
	public void mouseReleased(MouseEvent e) {
		if (!isDragging || modele == null) {
			isDragging = false;
			return;
		}

		updateGeometry();
		int[] cell = pixelToCell(e.getX(), e.getY());

		if (cell != null) {
			int targetLine = cell[0];
			int targetCol = cell[1];
			Move move = new Move(targetLine, targetCol);

      if(modele.validTurn(move) && !modele.isCurrentPlayerAI()){
		if (game.getCurrentState() == State.TUTORIAL && (TutorialState.moveStage()||TutorialState.jumpStage()||TutorialState.jumpStageAfter())){
				if( (TutorialState.jumpStage() && (move.getColumn()!=4 || move.getLine()!=3)) ||
				(TutorialState.jumpStageAfter() && (move.getColumn()!=5 || move.getLine()!=2)) )
				{isDragging = false ; return;}
			TutorialState.nextStage();
			}
        	modele.playTurn(move);
			gameBoard.set_ClickPlayerPreview(false);
		    game.doAITurnIfNeeded();
		} else {
				gameBoard.set_ClickPlayerPreview(!gameBoard.get_ClickPlayerPreview());
        game.doAITurnIfNeeded();
      }
    }

    isDragging = false;
    game.repaint();
  }

		public boolean isDragging()   { return isDragging; }
		public int getDragPixelX()    { return dragPixelX; }
		public int getDragPixelY()    { return dragPixelY; }
		public int getHoveredLine()   { return hoveredLine; }
		public int getHoveredCol()    { return hoveredCol; }
		public int getPawnLine()      { return pawnLine; }
		public int getPawnCol()       { return pawnCol; }
}
