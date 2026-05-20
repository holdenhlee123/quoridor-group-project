package Global;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public class OurConfiguration {
    private Properties properties;
    private static OurConfiguration is_instance = null;

    // we need the string to write the necessary information in the defaultQuoridor.cfg
    private static final String DEFAULT_CONFIG_CONTENT =
        "line=10\n" +
        "column=10\n" +
        "new_game=true\n" +
        "mode_vue=graphique\n" +
        "preview=true\n"+
        "mainMenu=Default\n"+
        "skinPawn=Default\n"+
        "skinWall=Default\n"+
        "skinTable=Default\n"+
        "skinBoardPreview=Default\n"+
        "skinBoardWithoutPreview=Default\n"+
        "skinButton=Default\n"+
        "skinPlayerBoard=Default\n"+
        "skinButton=Default\n";

    private OurConfiguration(Path configPath) throws IOException {
        this.properties = new Properties();
        if (!Files.exists(configPath)) {
            Files.createFile(configPath);
            Files.write(configPath, DEFAULT_CONFIG_CONTENT.getBytes());
        }
        try (InputStream input = Files.newInputStream(configPath)) {
            properties.load(input);
        }
    }

    public static OurConfiguration instance() {
        if (is_instance == null) {
            try {
                Path configPath = Paths.get(System.getProperty("user.home"), "defaultQuoridor.cfg");
                is_instance = new OurConfiguration(configPath);
            } catch (IOException e) {
                System.err.println("Erreur lors de la création ou de la lecture du fichier de configuration : " + e.getMessage());
                is_instance = new OurConfiguration();
            }
        }
        return is_instance;
    }

    private OurConfiguration() {
        this.properties = new Properties();
    }

    public String getProperty(String propertyName) {
        return properties.getProperty(propertyName, "");
    }

    public static InputStream open(String fileName){
        InputStream result = OurConfiguration.class.getClassLoader().getResourceAsStream(fileName);
        if (result == null) {
            System.err.println("ERREUR : impossible de trouver le fichier : " + fileName);
           //System.exit(2);
        }
        return result;
    }

}
