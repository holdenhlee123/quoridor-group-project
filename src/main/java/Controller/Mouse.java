package Controller;

import View.MyButton;
import java.awt.event.*;
import java.util.List;
import javax.swing.*;

public class Mouse implements MouseListener, MouseMotionListener{
    private List<MyButton> buttons;
    private JComponent component;

    public Mouse(List<MyButton> buttons, JComponent component) {
        this.buttons = buttons;
        this.component = component;
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        for (MyButton button : buttons) {
            if (button.contains(e.getPoint())) {
                button.click();
                break;
            }
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {
        
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        
    }

    @Override
    public void mouseEntered(MouseEvent e) {
        
    }

    @Override
    public void mouseExited(MouseEvent e) {
        
    }

    /* -------------- MOUSE MOTION LISTENER ------------- */
    @Override
    public void mouseMoved(MouseEvent e){
        for (MyButton button : buttons) {
            button.setHovered(button.contains(e.getPoint()));
        }
        component.repaint(); 
    }
    
    @Override
    public void mouseDragged(MouseEvent e) {
        
    }

    // needed to update position of buttons for each state
    public void setButtons(List<MyButton> newButtons) {
        this.buttons = newButtons;
    }
}