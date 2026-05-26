package Global;

import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

import View.Images;

public class OurConfiguration {
  private Properties properties;
  private static OurConfiguration is_instance = null;
  private static final List<String> Skins = Arrays.asList("Default", "Gaufre","prototype");
  private static final boolean WhiteFont[] = {true, true, false};
  private static int skinNum = 0;

  private static String SKIN_CONFIG;

  private static String GAME_CONFIG = "mode_vue=graphique\n" +
      "preview=true\n";

  private static void setSkin() {
    String currSkin = Skins.get(skinNum);
    SKIN_CONFIG = "mainMenu=" + currSkin + "\n" +
        "skinPawn=" + currSkin + "\n" +
        "skinWall=" + currSkin + "\n" +
        "skinTable=" + currSkin + "\n" +
        "skinBoardPreview=" + currSkin + "\n" +
        "skinBoardWithoutPreview=" + currSkin + "\n" +
        "skinButton=" + currSkin + "\n" +
        "skinPlayerBoard=" + currSkin + "\n" +
        "skinButton=" + currSkin + "\n";
  }

  private OurConfiguration(Path configPath) throws IOException {
    setSkin();
    this.properties = new Properties();
    if (!Files.exists(configPath)) {
      Files.createFile(configPath);
      Files.write(configPath, (GAME_CONFIG + SKIN_CONFIG).getBytes());
    }
    try (InputStream input = Files.newInputStream(configPath)) {
      properties.load(input);
      String curSkin = this.getProperty("mainMenu");
      for (int i = 0; i < Skins.size(); i++) {
        if (Skins.get(i).equals(curSkin)) {
          skinNum = i;
          break;
        }
      }
    }
  }

  private static void updateConfig(Path configPath) throws IOException {
    setSkin();
    Files.write(configPath, (GAME_CONFIG + SKIN_CONFIG).getBytes());
    try (InputStream input = Files.newInputStream(configPath)) {
      is_instance.properties.load(input);
    }
  }

  public static void cycleSkin() {
    skinNum = (skinNum + 1) % Skins.size();
    setSkin();
    System.out.println("skin: " + Skins.get(skinNum));
    try {
      updateConfig(Paths.get(System.getProperty("user.home"), "defaultQuoridor.cfg"));
    } catch (Exception e) {
      System.err.println("Failed to updateConfig");
    }
    Images.chooseImage();
  }
  public static Color FontColor(){
    return WhiteFont[skinNum]? Color.WHITE : Color.BLACK;
  }

  public static OurConfiguration instance() {
    if (is_instance == null) {
      try {
        Path configPath = Paths.get(System.getProperty("user.home"), "defaultQuoridor.cfg");
        is_instance = new OurConfiguration(configPath);
      } catch (IOException e) {
        System.err
            .println("Erreur lors de la création ou de la lecture du fichier de configuration : " + e.getMessage());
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

  public static InputStream open(String fileName) {
    InputStream result = OurConfiguration.class.getClassLoader().getResourceAsStream(fileName);
    if (result == null) {
      System.err.println("ERREUR : impossible de trouver le fichier : " + fileName);
      // System.exit(2);
    }
    return result;
  }

  public static String getCurrentSkinName() {
    return Skins.get(skinNum);
  }

}
