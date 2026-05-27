package View;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.Rectangle;

import Global.OurConfiguration;

public class MyButton {
  private int x, y, width, height;
  private String text;
  private boolean isHovered;
  private Color defaultColor;
  private Color hoverColor;
  private Color textColor;
  private Font font;
  private Runnable onClickAction;

  public MyButton(int x, int y, int width, int height, String text, int fontSize, Runnable onClickAction) {
    this.x = x;
    this.y = y;
    this.width = width;
    this.height = height;
    this.text = text;
    this.onClickAction = onClickAction;
    this.defaultColor = new Color(150, 150, 150); // Gris clair
    this.hoverColor = new Color(100, 100, 100); // Gris foncé
    this.textColor = OurConfiguration.FontColor();
    this.font = new Font("Adwaita Mono", Font.BOLD, fontSize);
    this.isHovered = false;

  }


  public void draw(Graphics2D g2d, boolean useSkin ) {
    if (Images.ButtonON == null || Images.ButtonOFF == null || useSkin){
    g2d.setColor(isHovered ? hoverColor : defaultColor);
    g2d.fillRect(x, y, width, height);

    g2d.setColor(textColor);}
    else {
      Image thisButtonImage = !isHovered? Images.ButtonON : Images.ButtonOFF;
      g2d.drawImage(thisButtonImage, x,y,width,height, null);
      }
    
    g2d.setFont(font);
    FontMetrics fm = g2d.getFontMetrics();
    int textX = x + (width - fm.stringWidth(text)) / 2;
    int textY = y + (height - fm.getHeight()) / 2 + fm.getAscent();
    g2d.drawString(text, textX, textY);
  }

  

  public void draw_circle(Graphics2D g2d) {
    g2d.setColor(isHovered ? hoverColor : defaultColor);
    g2d.fillOval(x, y, width, height);

    g2d.setColor(textColor);
    g2d.setFont(font);
    FontMetrics fm = g2d.getFontMetrics();
    int textX = x + (width - fm.stringWidth(text)) / 2;
    int textY = y + (height - fm.getHeight()) / 2 + fm.getAscent();
    g2d.drawString(text, textX, textY);
  }

  public boolean contains(Point point) {
    return new Rectangle(x, y, width, height).contains(point);
  }

  public void setHovered(boolean hovered) {
    isHovered = hovered;
  }

  public void click() {
    if (onClickAction != null) {
      onClickAction.run();
    }
  }

  public String getString() {
    return text;
  }

  public void setDefaultColor(Color color) {
    this.defaultColor = color;
  }

  public void setHoverColor(Color color) {
    this.hoverColor = color;
  }
}
