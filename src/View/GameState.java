package View;

import java.awt.Graphics2D;

public interface GameState {
    void draw(Graphics2D g2d, int width, int height, int animationFrame);
}