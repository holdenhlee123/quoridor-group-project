
import Global.OurConfiguration;
import View.Game;
import java.awt.*;
import javax.swing.*;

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

        try {
            start(frame);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        frame.setVisible(true);
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        frame.setResizable(true);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(720,720));
        frame.setLocationRelativeTo(null); // Centre la fenêtre
        frame.setVisible(true);
    }

    public void start(JFrame frame) {
        Game gamePanel = new Game(frame);
        frame.add(gamePanel, BorderLayout.CENTER);
    }
}