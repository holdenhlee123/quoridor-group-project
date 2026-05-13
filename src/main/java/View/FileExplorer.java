package View;

import java.nio.file.Paths;
import javax.swing.JFileChooser;
import javax.swing.JFrame;

public class FileExplorer {
    
    public static String getFile(JFrame parentFrame) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setCurrentDirectory(Paths.get("").toAbsolutePath().toFile());
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        JFrame explorateurFrame = new JFrame("Sélecteur de fichier");
        explorateurFrame.setSize(400, 200);
        explorateurFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        explorateurFrame.setLayout(null);
        int result = fileChooser.showOpenDialog(parentFrame);

        if (result == JFileChooser.APPROVE_OPTION) {
            return fileChooser.getSelectedFile().getAbsolutePath();
        }
        return null;
    }
}