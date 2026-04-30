package View;

import java.awt.*;

public class MyButton {
    private int x, y, width, height;
    private String text;
    private boolean isHovered;
    private Color defaultColor;
    private Color hoverColor;
    private Color textColor;
    private Font font;
    private Runnable onClickAction;

    public MyButton(int x, int y, int width, int height, String text, Runnable onClickAction) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.text = text;
        this.onClickAction = onClickAction;
        this.defaultColor = new Color(150, 150, 150); // Gris clair
        this.hoverColor = new Color(100, 100, 100);   // Gris foncé
        this.textColor = Color.WHITE;
        this.font = new Font("Arial", Font.BOLD, 20);
        this.isHovered = false;
    }

    // Dessine le bouton
    public void draw(Graphics2D g2d) {
        // Dessine le rectangle du bouton
        g2d.setColor(isHovered ? hoverColor : defaultColor);
        g2d.fillRect(x, y, width, height);

        // Dessine le texte
        g2d.setColor(textColor);
        g2d.setFont(font);
        FontMetrics fm = g2d.getFontMetrics();
        int textX = x + (width - fm.stringWidth(text)) / 2;
        int textY = y + (height - fm.getHeight()) / 2 + fm.getAscent();
        g2d.drawString(text, textX, textY);
    }

    // Vérifie si la souris est sur le bouton
    public boolean contains(Point point) {
        return new Rectangle(x, y, width, height).contains(point);
    }

    // Met à jour l'état de survol
    public void setHovered(boolean hovered) {
        isHovered = hovered;
    }

    // Appelle l'action au clic
    public void click() {
        if (onClickAction != null) {
            onClickAction.run();
        }
    }
}