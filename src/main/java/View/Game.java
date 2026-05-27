package View;

import Controller.*;
import Structures.*;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.MultipleGradientPaint.CycleMethod;
import java.awt.RadialGradientPaint;
import java.awt.geom.Point2D;
import java.util.ArrayList;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.Timer;


import Global.*;

import AI.AI;

public class Game extends JComponent {
  private Gamefile gameFile;

  public WallPreview wallpreview;
  public WallMouseController wallController;
  public PawnMouseController pawnController;

  private State currentState = State.MAIN_MENU;
  private Timer timerRepaint;
  private int caseSize, height, width;
  private JFrame parentFrame;

  private MenuPrincipal menuPrincipal;
  private Credits_State credit;
  private GameBoard_State gameBoard;
  private ChoosePlayer_State choiceMenu;
  private GameOptions gameOptions;
  private HelpState gameHelp;
  private GameOverState gameOver;
  private OptionsState options;
  private TutorialState tutorial;
  private GameBoardView gameBoardView;
  private Mouse mouseListener;
  private Keyboard keyboardListener;

  private Timer timerGlow;
  private float glowingState = (float) Math.PI;

  private AIMaker aiMaker;
  private AIController aiControl;
  private ControllerMediator mediator;
  private Turn hint;
  private int playerFlag = 0;
  // for detecting player changes and removing hints accordingly

  public Game(JFrame parentFrame) {
    this.parentFrame = parentFrame;

    setFocusable(true);
    requestFocusInWindow();
    setLayout(null);

    timerRepaint = new Timer(16, ev -> repaint());
    timerRepaint.start();

    timerGlow = new Timer(40, ev -> {
      glowingState += 0.1f;
      if (glowingState >= Math.PI) {
        glowingState = -(float) Math.PI;
      }
    });
    timerGlow.start();

    mediator = new ControllerMediator(this);

    mouseListener = new Mouse(new ArrayList<>(), this);
    addMouseListener(mouseListener);
    addMouseMotionListener(mouseListener);

    keyboardListener = new Keyboard(this);
    addKeyListener(keyboardListener);

    menuPrincipal = new MenuPrincipal(this);
    credit = new Credits_State(this);

    choiceMenu = new ChoosePlayer_State(this);

    wallpreview = new WallPreview();

    gameBoard = new GameBoard_State(this);

    wallController = new WallMouseController(this, wallpreview);

    pawnController = new PawnMouseController(this);

    gameOptions = new GameOptions(this, gameBoard);

    gameHelp = new HelpState(this);

    gameOver = new GameOverState(this);

    aiControl = new AIController(this);

    gameBoardView = new GameBoardView(this, gameBoard);

    options = new OptionsState(this);
    
  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    Graphics2D g2d = (Graphics2D) g;
    initBasicValue();

    switch (currentState) {
      case MAIN_MENU:
        choiceMenu.setVisible(false);
        gameFile = null;
        mouseListener.setButtons(menuPrincipal.getButtons());
        menuPrincipal.drawMainMenu(g2d);
        break;
      case PLAYER_SELECTION:
        mouseListener.setButtons(choiceMenu.getButtons());
        choiceMenu.drawPlayerSelection(g2d);
        break;
      case LOADING:
      case SAVE:
        // handle in the setState with handle___State()
        break;
      case GAME_OPTIONS:
        gameHelp.setVisible(false);
        choiceMenu.setVisible(false);
        mouseListener.setButtons(gameOptions.getButtons());
        gameOptions.drawGameOptions(g2d);
        break;
      case OPTIONS:
        mouseListener.setButtons(options.getButtons());
        gameHelp.setVisible(false);
        options.drawOptions(g2d);
        break;
      case CREDITS:
        mouseListener.setButtons(credit.getButtons());
        credit.drawCredits(g2d);
        break;
      case HELP:
        if (gameFile == null) {
          mouseListener.setButtons(gameHelp.getButtons(true));
        } else {
          mouseListener.setButtons(gameHelp.getButtons(false));
        }
        gameHelp.drawHelp(g2d);
        break;
      case BOARDGAME:
        wallController.set_modele(gameFile.modele);
        pawnController.set_modele(gameFile.modele);

        keyboardListener.setModel(gameFile.modele);
        keyboardListener.setGameBoard(gameBoard);

        mediator.setModel(gameFile.modele);

        gameHelp.setVisible(false);
        mouseListener.setButtons(gameBoard.getButtons());
        gameBoard.set_modele(gameFile.modele);
        gameBoard.drawGameBoard(g2d);
        if(gameFile.modele.getActivePlayer() != playerFlag) {
        	playerFlag = gameFile.modele.getActivePlayer();
        	removeHint();
        }
        if(hint != null) {
        	gameBoard.draw_hint(g2d, hint);
        }
        break;
      case GAMEOVER:
        choiceMenu.setVisible(false);
        mouseListener.setButtons(gameOver.getButtons());
        gameOver.setGameBoard(gameBoardView);
        gameOver.drawGameOver(g2d);
        break;
      case BOARDGAME_VIEW:
        gameHelp.setVisible(false);
        mouseListener.setButtons(gameBoardView.getButtons());
        gameBoardView.DrawViewBoard(g2d);
        break;
      case TUTORIAL:
        
         wallController.set_modele(gameFile.modele);
        pawnController.set_modele(gameFile.modele);
        gameHelp.setVisible(false);
        mouseListener.setButtons(tutorial.getButtons());
        tutorial.drawGameBoard(g2d);
        break;
      case QUIT:
        System.exit(1);
        break;
      default:
        break;
    }
  }

  private void handleLoadingState() {
    SwingUtilities.invokeLater(() -> {
      String selectedFile = FileExplorer.getFile(parentFrame);
      Gamefile temp = Gamefile.load(selectedFile);
      if (temp != null) {
        System.out.println("Fichier sélectionné : " + selectedFile);
        setGame(temp);
        setState(State.BOARDGAME);
      } else {
        System.err.println("Loading process failed.");
        if (currentState == State.MAIN_MENU) {
          setState(State.MAIN_MENU);
        } else {
          setState(State.GAME_OPTIONS);
        }
      }
    });
  }

  private void handleSavingState() {
    SwingUtilities.invokeLater(() -> {
      String selectedFile = FileExplorer.getFile(parentFrame);
      try {
        if (selectedFile != null) {
          System.out.println("DEBUG SAVE Fichier sélectionné : " + selectedFile);
          gameFile.save(selectedFile);
          setState(State.GAME_OPTIONS);
        }
      } catch (Exception e) {
        System.err.println("Saving process failed.");
        setState(State.GAME_OPTIONS);
      }
    });
  }

  public void setState(State newState) {
    if (newState == State.LOADING) {
      handleLoadingState();
    } else if (newState == State.SAVE) {
      handleSavingState();
      
    }else if (newState == State.TUTORIAL){
         tutorial = new TutorialState(this,gameBoard);
         this.currentState = newState;
      } else {
      this.currentState = newState;
      if(newState == State.GAME_OPTIONS && aiControl != null) {
    	aiControl.pauseTurnTimer();
      }
      if ((newState == State.BOARDGAME) && wallController != null)
    	  doAITurnIfNeeded();
    }
  }

  private void initBasicValue() {
    this.height = getHeight();
    this.width = getWidth();
    this.caseSize = Math.min(height / 22, width / 37);
  }

  public int getcaseSize() {
    return caseSize;
  }

  public int getWidthGame() {
    return width;
  }

  public int getHeightGame() {
    return height;
  }

  public State getCurrentState() {
    return currentState;
  }

  public void setGame(Gamefile game) {
    this.gameFile = game;
    this.aiMaker = new AIMaker(game);
  }

  public Gamefile getGameFile() {
    return gameFile;
  }

  public GameBoard_State get_GameBoard() {
    return gameBoard;
  }

  public PawnMouseController getPawnController() {
    return pawnController;
  }

  public void drawGlow(Graphics2D g2d, int x, int y, int width, int height, float zoom) {
    if (gameFile.modele == null || gameFile.modele.getWinningPlayer() != 0) {
      return;
    }

    // set the color of the glow
    float cr = 250 / 255f;
    float cg = 250 / 255f;
    float cb = 0 / 255f;

    // set size of the glow
    // int width_glow = (int) Math.round(zoom*caseSize);
    // int height_glow = (int) Math.round(zoom*caseSize);

    float[] dist = { 0.0f, (3 + (float) Math.cos(glowingState)) / 4 };
    Color[] colors = { new Color(cr, cg, cb, 1f), new Color(cr, cg, cb, 0f) };

    Point2D center = new Point2D.Float(x + caseSize / 2, y + caseSize / 2);
    g2d.setPaint(new RadialGradientPaint(center, width, center, dist, colors, CycleMethod.NO_CYCLE));
    g2d.fillRect(x - width, y - height, width * 4, height * 4);
  }

  public boolean isCurrentPlayerAI() {
    return aiMaker != null && aiMaker.isCurrentPlayerAI(gameFile.modele);
  }

  public void doAITurnIfNeeded() {
    if(aiControl == null
    || aiMaker == null
    || !aiMaker.isCurrentPlayerAI(gameFile.modele)
    || (gameFile.modele.getWinningPlayer() != 0)){
      return;
    }
    aiControl.requestTurnIfNecessary(gameFile.modele, aiMaker.getCurrentAI(gameFile.modele));
  }

  public void playAITurn(Turn t) {
	if (gameFile.modele.validTurn(t)) {
	  gameFile.modele.playTurn(t);
	  if(aiMaker.isCurrentPlayerAI(gameFile.modele)) {
		doAITurnIfNeeded();
	  }
	} else {
	  System.err.println("Invalid move attempted by AICalculator");
	}
  }

  public void getHintIfNeeded() {
	if(aiControl == null
    || aiMaker == null
    || aiMaker.isCurrentPlayerAI(gameFile.modele) // only human players can ask for hints
    || (gameFile.modele.getWinningPlayer() != 0)){
      return;
    }
	aiControl.requestHint(gameFile.modele);
  }

  public void showHint(Turn t) {
	  this.hint = t;
  }

  public void removeHint() {
	  this.hint = null;
  }

  public void interruptAICalculation() {
	  if(aiControl != null) {
		  aiControl.interruptCalculator();
	  }
  }

  public ControllerMediator getMediator() {
	  return this.mediator;
  }

  public Gamefile get_gamefile(){
    return gameFile;
  }
}
