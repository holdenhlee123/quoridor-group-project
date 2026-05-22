package View;

import java.awt.Font;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import Global.OurConfiguration;
import Global.State;

public class MenuPrincipal {
  private List<MyButton> buttons;
  private Game gameMenuPrincipal;
  private int lastCaseSize = -1;
  private int lastHeight = -1;
  private int lastWidth = -1;

  public MenuPrincipal(Game game) {
    this.gameMenuPrincipal = game;
    this.buttons = new ArrayList<>();
  }

  private void updateButtonsIfNeeded() {
    int currentCaseSize = gameMenuPrincipal.getcaseSize();
    int fontsize = currentCaseSize*6/10;
    int buttonXSoThatItIsAtTheMiddle = (gameMenuPrincipal.getWidth() - (currentCaseSize * 6)) / 2;
    int buttonYSoThatItIsBelowTheTitle = gameMenuPrincipal.getHeight() * 4 / 10;
    if (currentCaseSize != lastCaseSize || lastHeight != gameMenuPrincipal.getHeight()
        || lastWidth != gameMenuPrincipal.getWidth()) {
      lastCaseSize = currentCaseSize;
      lastHeight = gameMenuPrincipal.getHeight();
      lastWidth = gameMenuPrincipal.getWidth();
      buttons.clear(); // delete old button

      // redraw all the button
      buttons.add(new MyButton(buttonXSoThatItIsAtTheMiddle, buttonYSoThatItIsBelowTheTitle, currentCaseSize * 6,
          currentCaseSize * 2,
          "New Game", fontsize,
          () -> gameMenuPrincipal.setState(State.PLAYER_SELECTION)));
      buttons.add(new MyButton(buttonXSoThatItIsAtTheMiddle, buttonYSoThatItIsBelowTheTitle + currentCaseSize * 5 / 2,
          currentCaseSize * 6, currentCaseSize * 2,
          "Load", fontsize,
          () -> gameMenuPrincipal.setState(State.LOADING)));
      // TODO need to change GAME_OPTION to OPTION because is not the same state !
      buttons.add(new MyButton(buttonXSoThatItIsAtTheMiddle, buttonYSoThatItIsBelowTheTitle + currentCaseSize * 10 / 2,
          currentCaseSize * 6, currentCaseSize * 2,
          "Options", fontsize,
          () -> gameMenuPrincipal.setState(State.OPTIONS)));
      buttons.add(new MyButton(buttonXSoThatItIsAtTheMiddle, buttonYSoThatItIsBelowTheTitle + currentCaseSize * 15 / 2,
          currentCaseSize * 6, currentCaseSize * 2,
          "Credits", fontsize,
          () -> gameMenuPrincipal.setState(State.CREDITS)));
      buttons.add(new MyButton(buttonXSoThatItIsAtTheMiddle, buttonYSoThatItIsBelowTheTitle + currentCaseSize * 20 / 2,
          currentCaseSize * 6, currentCaseSize * 2,
          "Quit", fontsize,
          () -> gameMenuPrincipal.setState(State.QUIT)));
    }
  }

  public void drawMainMenu(Graphics2D g2d) {
    updateButtonsIfNeeded();
    // TODO Update the image of the background
    g2d.drawImage(Images.backgroundMainMenu, 0, 0, gameMenuPrincipal.getWidth(), gameMenuPrincipal.getHeight(), null);

    g2d.setColor(OurConfiguration.FontColor());
    g2d.setFont(new Font("Adwaita Mono", Font.BOLD, gameMenuPrincipal.getcaseSize() * 4));
    // int titleWidth = g2d.getFontMetrics().stringWidth("Quoridor");
    // g2d.drawString("Quoridor", (gameMenuPrincipal.getWidth() - titleWidth) / 2,
    // gameMenuPrincipal.getcaseSize() * 4);

    for (MyButton button : buttons) {
      button.draw(g2d, false);
    }
  }

  public List<MyButton> getButtons() {
    return buttons;
  }
}
