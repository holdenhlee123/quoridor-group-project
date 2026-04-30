package Controller;

import View.MyButton;
import java.awt.event.*;
import java.util.List;
import javax.swing.*;

public class Mouse {
    private List<MyButton> buttons;
    private JComponent component;

    public Mouse(List<MyButton> buttons, JComponent component) {
        this.buttons = buttons;
        this.component = component;
        initListeners();
    }

    private void initListeners() {
        // Écouteur de mouvement de souris
        component.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                for (MyButton button : buttons) {
                    button.setHovered(button.contains(e.getPoint()));
                }
                component.repaint(); // Rafraîchit l'affichage
            }
        });

        // Écouteur de clic
        component.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                for (MyButton button : buttons) {
                    if (button.contains(e.getPoint())) {
                        button.click();
                    }
                }
            }
        });
    }
}