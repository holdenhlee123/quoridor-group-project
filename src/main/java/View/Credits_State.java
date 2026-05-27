package View;

import java.awt.Font;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import Global.OurConfiguration;
import Global.State;

public class Credits_State {
  private List<MyButton> buttons;
  private Game gameMenuPrincipal;
  private int lastCaseSize = -1;

  public Credits_State(Game game) {
    this.gameMenuPrincipal = game;
    this.buttons = new ArrayList<>();
  }

  private void updateButtonsIfNeeded() {
    int currentCaseSize = gameMenuPrincipal.getcaseSize();
    if (currentCaseSize != lastCaseSize) {
      lastCaseSize = currentCaseSize;
      buttons.clear(); // delete old button

      // redraw the button
      buttons.add(new MyButton(0, 0, currentCaseSize * 6, currentCaseSize * 2, "Return to menu", 20,
          () -> gameMenuPrincipal.setState(State.OPTIONS)));
    }
  }

  public void drawCredits(Graphics2D g2d) {
     g2d.drawImage(Images.background, 0, 0, gameMenuPrincipal.getWidth(), gameMenuPrincipal.getHeight(), null);
    updateButtonsIfNeeded();
    g2d.setColor(OurConfiguration.FontColor());
    drawName(g2d, "Credits", 4, 4);

    drawName(g2d, "Tutor : Kouds HALITIM", 1, 6);
    drawName(g2d, "Esmeralda MAGNIN", 1, 8);
    drawName(g2d, "Davin ROLAND", 1, 10);
    drawName(g2d, "Duy Minh LE", 1, 12);
    drawName(g2d, "Holden LEE", 1, 14);
    drawName(g2d, "Mengxin YUAN", 1, 16);
    drawName(g2d, "Ayham DLIKAN", 1, 18);
    drawName(g2d, "Game made by Mirko MARCHESI", 1, 20);
    for (MyButton button : buttons) {
      button.draw(g2d,false);
    }

  }

  void drawName(Graphics2D g2d, String name, int sizeFont, int positionY) {
    int currentCaseSize = gameMenuPrincipal.getcaseSize();
    g2d.setFont(new Font("Times New Roman", Font.BOLD, currentCaseSize * sizeFont));
    int nameWidth = g2d.getFontMetrics().stringWidth(name);
    g2d.drawString(name, (gameMenuPrincipal.getWidthGame() - nameWidth) / 2,
        gameMenuPrincipal.getcaseSize() * positionY);
  }

  public List<MyButton> getButtons() {
    return buttons;
  }
}
