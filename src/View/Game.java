package View;

import Global.State;
import java.awt.*;
import javax.swing.*;

public class Game extends JComponent {
    private State currentState = State.MAIN_MENU;
    private Timer timerRepaint;
    private int caseSize, height, width;
    private JFrame parentFrame; 

    private MenuPrincipal menuPrincipal;

    public Game(JFrame parentFrame) {
        this.parentFrame = parentFrame;

        setFocusable(true);
        requestFocusInWindow();

        timerRepaint = new Timer(16, ev -> repaint());
        timerRepaint.start();

        // Initialise MenuPrincipal avec this
        menuPrincipal = new MenuPrincipal(this);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        initBasicValue();

        // Fond noir
        g2d.setColor(Color.BLACK);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        switch (currentState) {
            case MAIN_MENU:
                menuPrincipal.drawMainMenu(g2d); // Appel sur l'instance
                break;
            case PLAYER_SELECTION:
                drawPlayerSelection(g2d); // TODO add posibility to go backward and choose name for player and the type of player (same as the ugly waffle)
                break;
            case LOADING:
                // handle in the setState
                break;
            case GAME:
                drawGame(g2d);
                break;
            case GAME_OPTIONS:
                drawGameOptions(g2d); // TODO add music and skin BUT AFTER EVERYTHING ELSE 
                break;
            case CREDITS:
                drawCredits(g2d); // TODO add posibility to go backward
                break;
            case HELP:
                drawHelp(g2d);
                break;
            case QUIT:
                System.exit(1);
                break;
            default:
                break;
        }
    }

    private void drawPlayerSelection(Graphics2D g2d) {
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 30));
        g2d.drawString("Choix du Joueur", 250, 100);
    }

    private void drawGame(Graphics2D g2d) {
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 30));
        g2d.drawString("Écran de Jeu", 250, 100);
    }

    private void drawGameOptions(Graphics2D g2d) {
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 30));
        g2d.drawString("Options en Jeu", 250, 100);
    }

    private void drawCredits(Graphics2D g2d) {
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 30));
        g2d.drawString("Crédits", 250, 100);
        g2d.drawString("Esmeralda Magnin", 150, 200);
    }

    private void drawHelp(Graphics2D g2d) {
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 30));
        g2d.drawString("Aide", 250, 100);
        g2d.drawString("Utilisez la souris pour naviguer", 100, 200);
    }

    private void handleLoadingState() {
        SwingUtilities.invokeLater(() -> {
            String selectedFile = LoadingState.getFile(parentFrame);
            if (selectedFile != null) {
                System.out.println("Fichier sélectionné : " + selectedFile);
                // TODO modify after integration of the model
                setState(State.MAIN_MENU); 
            } else {
                setState(State.MAIN_MENU); 
            }
        });
    }

    public void setState(State newState) {
        if (newState == State.LOADING) {
            handleLoadingState();
        } else {
            this.currentState = newState;
        }
        repaint();
    }

    private void initBasicValue() {
        this.height = getHeight();
        this.width = getWidth();
        this.caseSize = Math.min(height / 22, width / 10);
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
}