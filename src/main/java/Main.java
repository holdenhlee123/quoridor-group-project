
import java.awt.BorderLayout;
import java.awt.Dimension;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import Global.OurConfiguration;
import View.Game;

public class Main implements Runnable {
    public static void main(String[] args) {
        if (OurConfiguration.instance().getProperty("mode_vue").equals("graphique")) {
            SwingUtilities.invokeLater(new Main());
        } else {
            System.out.println("affichage terminale");
        }
    }

    @Override
    public void run() {
        JFrame frame = new JFrame("Quoridor");
        frame.setLayout(new BorderLayout());

        frame.setVisible(true);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setResizable(true);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(720,720));
        frame.setLocationRelativeTo(null);
        
        try {
            start(frame);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void start(JFrame frame) {
        Game gamePanel = new Game(frame);
        frame.add(gamePanel, BorderLayout.CENTER);
    }
}