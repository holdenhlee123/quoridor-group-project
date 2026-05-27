package View;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import Global.OurConfiguration;
import Global.State;

public class OptionsState {
  private List<MyButton> buttons;
  private Game gameMenuPrincipal;
  private int lastCaseSize = -1;
  private int lastHeight = -1;
  private int lastWidth = -1;

  public OptionsState(Game game) {
    this.gameMenuPrincipal = game;
    this.buttons = new ArrayList<>();
  }

  private void updateButtonsIfNeeded() {
    if (lastCaseSize != gameMenuPrincipal.getcaseSize() || lastWidth != gameMenuPrincipal.getWidth()
        || lastHeight != gameMenuPrincipal.getHeight()) {
      lastCaseSize = gameMenuPrincipal.getcaseSize();
      lastWidth = gameMenuPrincipal.getWidth();
      lastHeight = gameMenuPrincipal.getHeight();
      updateButtons();
    }
  }

  private void updateButtons() {
    int currentCaseSize = lastCaseSize;
    int buttonXSoThatItIsAtTheMiddle = (gameMenuPrincipal.getWidth() - (currentCaseSize * 6)) / 2;
    int buttonYSoThatItIsBelowTheTitle = gameMenuPrincipal.getHeight() * 4 / 10;
    int fontsize = currentCaseSize*6/10;

    buttons.clear(); // delete old button

    // redraw the button
    
    buttons.add(new MyButton(buttonXSoThatItIsAtTheMiddle, 
        buttonYSoThatItIsBelowTheTitle,
        currentCaseSize * 6,
         currentCaseSize * 2,
        "Change Skin", fontsize,
        () -> {
          OurConfiguration.cycleSkin();
          updateButtons();
        }
    ));

    buttons.add(new MyButton(buttonXSoThatItIsAtTheMiddle,
        buttonYSoThatItIsBelowTheTitle + currentCaseSize * 5 / 2,
          currentCaseSize * 6, 
          currentCaseSize * 2,
          "Rules", fontsize,
          () -> gameMenuPrincipal.setState(State.HELP)
    ));

    buttons.add(new MyButton(buttonXSoThatItIsAtTheMiddle, 
          buttonYSoThatItIsBelowTheTitle + currentCaseSize * 10 / 2,
          currentCaseSize * 6, currentCaseSize * 2,
          "Credits", fontsize,
          () -> gameMenuPrincipal.setState(State.CREDITS)
    ));


    buttons.add(new MyButton(buttonXSoThatItIsAtTheMiddle,
        buttonYSoThatItIsBelowTheTitle + currentCaseSize * 15 / 2,
        currentCaseSize * 6,
        currentCaseSize * 2,
        "Return", fontsize,
        () -> gameMenuPrincipal.setState(State.MAIN_MENU)
    ));

  }

  public void drawOptions(Graphics2D g2d) {
    g2d.drawImage(Images.backgroundMainMenu, 0, 0, gameMenuPrincipal.getWidth(), gameMenuPrincipal.getHeight(), null);
    updateButtonsIfNeeded();
    g2d.setColor(OurConfiguration.FontColor());
    for (MyButton button : buttons) {
      button.draw(g2d, false);
    }

  }

  public List<MyButton> getButtons() {
    return buttons;
  }
}
