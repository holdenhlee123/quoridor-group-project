package View;

import java.awt.Image;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;

import Global.OurConfiguration;

public final class Images {
  // public final static Image backgroundCredits =
  // loadImage("background_Credits",true);
  // public final static Image backgroundSpace = loadImage("Backgroud_Menu",true);
  public static Image backgroundMainMenu = loadImageMainMenu("backgroundMainMenu");
  // public final static Image backgroundParametre =
  // loadImage("Background_Parametre",true);

  public static Image BluePawn = loadImagePawn("BluePawn");
  public static Image RedPawn = loadImagePawn("RedPawn");
  public static Image Wall = loadImageWall("Wall");
  public static Image WallVertical = loadImageWallVertical("WallVertical");

  public static Image BoardPreview = loadImageBoardPreview("Board_With_Preview");
  public static Image BoardWithoutPreview = loadImageBoardWithoutPreview("Board_Without_Preview");
  public static Image background = loadImageTable("Background");

  public static Image PlayerNameBoard = loadImagePlayerNameBoard("PlayerNameBoard");
  public static Image PlayerNameBoardOpp = loadImagePlayerNameBoard("PlayerNameBoardOpp");
  public static Image PlayerNameBoardActive = loadImagePlayerNameBoard("PlayerNameBoardActive");
  public static Image ButtonON = loadImageButton("ButtonON");
  public static Image ButtonOFF = loadImageButton("ButtonOFF");

  private static Image loadImagePawn(String name) {
    return loadImage(
        TypeSkin.getRepoWithType(TypeSkin.PAWN) + OurConfiguration.instance().getProperty("skinPawn") + "/" + name);
  }

  private static Image loadImageWall(String name) {
    return loadImage(
        TypeSkin.getRepoWithType(TypeSkin.WALL) + OurConfiguration.instance().getProperty("skinWall") + "/" + name);
  }

  private static Image loadImageTable(String name) {
    return loadImage(TypeSkin.getRepoWithType(TypeSkin.BACKGROUND)
        + OurConfiguration.instance().getProperty("skinTable") + "/" + name);
  }

  private static Image loadImageBoardPreview(String name) {
    return loadImage(TypeSkin.getRepoWithType(TypeSkin.BOARD_PREVIEW)
        + OurConfiguration.instance().getProperty("skinBoardPreview") + "/" + name);
  }

  private static Image loadImageBoardWithoutPreview(String name) {
    return loadImage(TypeSkin.getRepoWithType(TypeSkin.BOARD_WITHOUT_PREVIEW)
        + OurConfiguration.instance().getProperty("skinBoardWithoutPreview") + "/" + name);
  }

  private static Image loadImageMainMenu(String name) {
    return loadImage(TypeSkin.getRepoWithType(TypeSkin.MAIN_MENU) + OurConfiguration.instance().getProperty("mainMenu")
        + "/" + name);
  }

  private static Image loadImageButton(String name) {
    try {
      String path = TypeSkin.getRepoWithType(TypeSkin.BUTTON) + OurConfiguration.instance().getProperty("skinButton")
          + "/" + name;
      InputStream in = OurConfiguration.open("Images/" + path + ".png");
      return ImageIO.read(in);
    } catch (Exception e) {
      return null;
    }
  }

  private static Image loadImageWallVertical(String name) {
    try {
      String path = TypeSkin.getRepoWithType(TypeSkin.WALL) + OurConfiguration.instance().getProperty("skinWall")
          + "/" + name;
      InputStream in = OurConfiguration.open("Images/" + path + ".png");
      return ImageIO.read(in);
    } catch (Exception e) {
      return null;
    }
  }

  private static Image loadImagePlayerNameBoard(String name) {
    try {
      System.out.print("loading" + TypeSkin.getRepoWithType(TypeSkin.MAIN_MENU)
          + OurConfiguration.instance().getProperty("mainMenu") + "/" + name);
      System.err.println("Loading imageplayerboard");
      String path = TypeSkin.getRepoWithType(TypeSkin.PLAYER_NAME_BOARD)
          + OurConfiguration.instance().getProperty("skinPlayerBoard") + "/" + name;
      InputStream in = OurConfiguration.open("Images/" + path + ".png");
      return ImageIO.read(in);
    } catch (Exception e) {
      System.err.println("Failed to load ImagePlayerBoard");
      return null;
    }
  }

  private static Image loadImage(String path) {
    InputStream in = OurConfiguration.open("Images/" + path + ".png");
    try {
      return ImageIO.read(in);
    } catch (IOException e) {
      System.err.println("ERREUR : impossible de charger l'image");
      System.exit(3);
    }
    return null;
  }

  public static void chooseImage() {
    BluePawn = loadImagePawn("BluePawn");
    RedPawn = loadImagePawn("RedPawn");
    Wall = loadImageWall("Wall");
    WallVertical = loadImageWallVertical("WallVertical");

    backgroundMainMenu = loadImageMainMenu("backgroundMainMenu");
    BoardPreview = loadImageBoardPreview("Board_With_Preview");
    BoardWithoutPreview = loadImageBoardWithoutPreview("Board_Without_Preview");
    background = loadImageTable("Background");
    PlayerNameBoard = loadImagePlayerNameBoard("PlayerNameBoard");
    PlayerNameBoardOpp = loadImagePlayerNameBoard("PlayerNameBoardOpp");
    PlayerNameBoardActive = loadImagePlayerNameBoard("PlayerNameBoardActive");
    ButtonON = loadImageButton("ButtonON");
    ButtonOFF = loadImageButton("ButtonOFF");
  }
}
