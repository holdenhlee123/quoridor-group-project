package View;

import java.nio.file.Paths;
import javax.swing.JFileChooser;
import javax.swing.JFrame;

public class LoadingState {
    
    public static String getFile(JFrame parentFrame) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setCurrentDirectory(Paths.get("").toAbsolutePath().toFile());
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);

        // Affiche le JFileChooser de manière modale (bloque la fenêtre parente)
        int result = fileChooser.showOpenDialog(parentFrame);

        if (result == JFileChooser.APPROVE_OPTION) {
            return fileChooser.getSelectedFile().getAbsolutePath();
        }
        return null;
    }
}