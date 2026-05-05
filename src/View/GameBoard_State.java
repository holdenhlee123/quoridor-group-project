package View;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import Global.*;

import Controller.*;

public class GameBoard_State {
    private List<MyButton> buttons;
    private Game gameBoard;
    int lastCaseSize = -1;

    private WallPreview wallPreview;

    public GameBoard_State(Game game, WallPreview wallprev) {
        this.gameBoard = game;
        this.buttons = new ArrayList<>(); // to add a getter
        this.wallPreview = wallprev;
    }

    private void updateButtonsIfNeeded() {
        int currentCaseSize = gameBoard.getcaseSize();
        if (currentCaseSize != lastCaseSize) {
            lastCaseSize = currentCaseSize;
            buttons.clear(); // delete old button

            buttons.add(new MyButton(currentCaseSize / 2, currentCaseSize / 2, currentCaseSize * 2, currentCaseSize * 2,
                    "≡", 50, () -> gameBoard.setState(State.GAME_OPTIONS)));

            buttons.add(new MyButton((gameBoard.getWidth() - (currentCaseSize * 3)),
                    currentCaseSize / 2, currentCaseSize * 2, currentCaseSize * 2,
                    "?", 50, () -> gameBoard.setState(State.HELP)));

            buttons.add(new MyButton(currentCaseSize * 3, gameBoard.getHeight() - (currentCaseSize * 3),
                    currentCaseSize * 2, currentCaseSize * 2,
                    "<", 50, null));

            buttons.add(new MyButton(currentCaseSize * 6, gameBoard.getHeight() - (currentCaseSize * 3),
                    currentCaseSize * 2, currentCaseSize * 2,
                    ">", 50, null));

            buttons.add(new MyButton(gameBoard.getWidth() - (currentCaseSize * 5),
                    (gameBoard.getHeight() - (currentCaseSize * 4)),
                    currentCaseSize * 3, currentCaseSize * 3,
                    "AI's HELP", 20, null));
        }

    }

    public void drawGameBoard(Graphics2D g2d) {
        updateButtonsIfNeeded();

        int currentCaseSize = gameBoard.getcaseSize();
        int posX, posY, rectWidth, rectHeight, boardX, boardY;

        rectWidth = currentCaseSize * 18;
        rectHeight = rectWidth;
        boardX = (gameBoard.getWidth() / 2) - (rectWidth / 2);
        boardY = currentCaseSize * 2 + currentCaseSize / 5;

        drawBoard(g2d, boardX, boardY, rectWidth, rectHeight);

        // place for player 1 and player 2's names
        Stroke original = g2d.getStroke();
        g2d.setStroke(new BasicStroke(5f));

        rectWidth = currentCaseSize * 10;
        rectHeight = currentCaseSize * 2;
        posX = (gameBoard.getWidth() / 2) - (rectWidth / 2);
        posY = 0;
        
        // V2 
        // draw_remaining_walls_V2(g2d, 10, posX + (rectWidth + currentCaseSize / 2),
        // posY + (rectHeight / 4), rectWidth, rectHeight);

        // draw player's names
        PlayerConfig config = gameBoard.getPlayerConfig();
        String name_P1 = config.getPlayer1Name();
        String name_P2 = config.getPlayer2Name();
        draw_player_name(g2d, posX, posY, rectWidth, rectHeight, Color.RED, name_P2);

        posY = gameBoard.getHeight() - rectHeight;
        draw_player_name(g2d, posX, posY, rectWidth, rectHeight, Color.BLUE, name_P1);


        draw_remaining_walls_V3(g2d, 10, posX + (rectWidth + currentCaseSize / 2), posY + (rectHeight / 4), rectWidth,
                rectHeight);

        // V2
        // draw_remaining_walls_V2(g2d, 10, posX + (rectWidth + currentCaseSize / 2),
        // posY + (rectHeight / 4), rectWidth, rectHeight);

        posY = (gameBoard.getHeight() - (currentCaseSize)) - (rectHeight / 4);
        draw_remaining_walls_V3(g2d, 10, posX + (rectWidth + currentCaseSize / 2), posY, rectWidth,
                rectHeight);

        g2d.setStroke(original);
        rectWidth = currentCaseSize * 7;

        // V1
        // rectHeight = currentCaseSize * 10;
        // posY = (gameBoard.getHeight() / 2) - (rectHeight / 2) - currentCaseSize / 2;
        // posX = currentCaseSize / 2;

        // draw_remaining_walls(g2d, new Color(30, 80, 180, 128),10, posX, posY,
        // rectWidth, rectHeight);

        // posX = (gameBoard.getWidth()) - rectWidth - (currentCaseSize / 2);
        // draw_remaining_walls(g2d, new Color(230, 40, 40, 128), 10, posX, posY,
        // rectWidth, rectHeight);


 

        if (wallPreview != null) {
            rectWidth = currentCaseSize * 18;
            drawWallPreview(g2d, wallPreview, boardX, boardY, currentCaseSize * 2);
        }

        draw_player(g2d, boardX, boardY, 0, 4, Color.RED);

        draw_player(g2d, boardX, boardY, 8, 4, Color.BLUE);
        

        for (MyButton button : buttons) {
            button.draw_circle(g2d);
        }
    }

    private void draw_player_name(Graphics2D g2d, int posX, int posY, int rectWidth, int rectHeight, Color color, String name){
        int currentCaseSize = gameBoard.getcaseSize();

        Color originColor = g2d.getColor();
        Font originFont = g2d.getFont();
        // space for name
        g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 128));
        g2d.fillRect(posX, posY, rectWidth, rectHeight);
        g2d.setColor(color);
        g2d.drawRect(posX, posY, rectWidth, rectHeight);
        
        // actually 'draw' the name
        g2d.setFont(new Font("Arial", Font.BOLD, currentCaseSize));
        
        FontMetrics fm = g2d.getFontMetrics();
        
        int x = posX + (rectWidth / 2) - (fm.stringWidth(name) / 2);
        int y = posY + (rectHeight - fm.getHeight()) / 2 + fm.getAscent();
        
        g2d.setColor(Color.WHITE);
        g2d.drawString(name, x, y);

        g2d.setColor(originColor);
        g2d.setFont(originFont);
    }
    
    private void draw_remaining_walls(Graphics2D g2d, Color color, int remaining_walls, int posX, int posY,
            int rectWidth, int rectHeight) {
        int currentCaseSize = gameBoard.getcaseSize();
        int wall_width = rectWidth / 12;
        int wall_height = rectHeight / 5;
        int margin_x = (rectWidth / 4) + (currentCaseSize / 9);
        int margin_y = rectHeight / 25;
        int baseX = posX + (currentCaseSize / 2) + (currentCaseSize / 4);
        int baseY = posY + (currentCaseSize / 2) + (currentCaseSize / 4);
        int offsetX = (margin_x + wall_width) / 2;

        g2d.setColor(color);
        g2d.fillRect(posX, posY, rectWidth, rectHeight);

        Stroke original = g2d.getStroke();
        g2d.setStroke(new BasicStroke(4f));
        g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 255));
        g2d.drawRect(posX, posY, rectWidth, rectHeight);
        g2d.setStroke(original);

        int[] counts = { 3, 2, 3, 2 };
        int[] offsetsX = { 0, offsetX, 0, offsetX };

        int walls_drawn = 0;
        g2d.setColor(Color.YELLOW);
        for (int row = 0; row < counts.length; row++) {
            int rowX = baseX + offsetsX[row];
            int rowY = baseY + row * (wall_height + margin_y);
            for (int col = 0; col < counts[row]; col++) {
                if (walls_drawn >= remaining_walls) {
                    break;
                }
                g2d.fillRect(rowX + col * (margin_x + wall_width), rowY, wall_width, wall_height);
                walls_drawn++;
            }
        }

        g2d.setColor(Color.GRAY);
        for (int row = 0; row < counts.length; row++) {
            int rowX = baseX + offsetsX[row];
            int rowY = baseY + row * (wall_height + margin_y);
            for (int col = 0; col < counts[row]; col++) {
                g2d.drawRect(rowX + col * (margin_x + wall_width), rowY, wall_width, wall_height);
            }
        }
    }

    private void draw_remaining_walls_V2(Graphics2D g2d, int remaining_walls, int posX, int posY, int rectWidth,
            int rectHeight) {
        int currentCaseSize = gameBoard.getcaseSize();
        int wallW = currentCaseSize / 3;
        int wallH = currentCaseSize + (currentCaseSize / 4);
        int fontSize = currentCaseSize;

        g2d.setColor(new Color(220, 200, 0, 180)); // yellow
        g2d.fillRect(posX, posY, wallW, wallH);
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawRect(posX, posY, wallW, wallH);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, fontSize));
        FontMetrics fm = g2d.getFontMetrics();
        String text = "x" + remaining_walls;
        int textX = posX + wallW + (currentCaseSize / 4);
        int textY = posY + (wallH / 2) + (fm.getAscent() / 2);
        g2d.drawString(text, textX, textY);

    }

    private void draw_remaining_walls_V3(Graphics2D g2d, int remaining_walls, int posX, int posY, int rectWidth,
            int rectHeight) {
        int currentCaseSize = gameBoard.getcaseSize();
        int wallW = currentCaseSize / 3;
        int wallH = currentCaseSize + (currentCaseSize / 4);
        int fontSize = currentCaseSize;

        g2d.setColor(new Color(220, 200, 0, 180)); // yellow
        g2d.fillRect(posX, posY, wallW, wallH); // first wall

        g2d.fillRect(posX + (currentCaseSize), posY + (currentCaseSize / 2), wallH, wallW); // second wall

        g2d.setColor(Color.YELLOW);
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawRect(posX, posY, wallW, wallH);

        g2d.drawRect(posX + (currentCaseSize), posY + (currentCaseSize / 2), wallH, wallW);

        g2d.setColor(Color.BLACK); //
        g2d.drawLine(posX + wallW + (currentCaseSize / 10), posY + wallH + (currentCaseSize / 10), // line between walls
                posX + (currentCaseSize), posY - currentCaseSize / 10); //

        g2d.setFont(new Font("Arial", Font.BOLD, fontSize)); // text
        FontMetrics fm = g2d.getFontMetrics();
        String text = "x" + remaining_walls;
        int textX = posX + 2 * wallW + (currentCaseSize * 2);
        int textY = posY + (wallH / 2) + (fm.getAscent() / 2);
        g2d.drawString(text, textX, textY);
    }

    private void drawBoard(Graphics2D g2d, int posX, int posY, int rectWidth, int rectHeight) {
        int currentCaseSize = gameBoard.getcaseSize();

        g2d.setColor(new Color(178, 102, 255, 128));
        g2d.fillRect(posX, posY, rectWidth, rectHeight);

        g2d.setColor(new Color(178, 102, 255));
        Stroke original = g2d.getStroke();
        g2d.setStroke(new BasicStroke((currentCaseSize / 4)));
        g2d.drawRect(posX, posY, rectWidth, rectHeight);

        g2d.setStroke(original);

        int margin_tile_width = rectWidth / 37;
        int margin_tile_height = rectHeight / 37;
        int tile_size_width = margin_tile_width * 3;
        int tile_size_height = margin_tile_height * 3;

        Color origin = g2d.getColor();
        g2d.setColor(Color.WHITE);
        for (int line = 0; line < 9; line++) {
            for (int column = 0; column < 9; column++) {
                g2d.fillRect((posX + (((column + 1) * rectWidth) / 37 + (column * (3 * rectWidth)) / 37)),
                        (posY + ((line + 1) * (rectHeight)) / 37 + (line * (3 * rectHeight)) / 37),
                        tile_size_width, tile_size_height);
            }
        }

        g2d.setColor(origin);
    }

    public void drawWallPreview(Graphics2D g2d, WallPreview preview, int boardX, int boardY, int cellSize) {
        if (!preview.isVisible())
            return;

        int currentCaseSize = gameBoard.getcaseSize();

        int line = preview.getLine();
        int col = preview.getCol();
        int thick = cellSize / 4;

        int rectWidth = currentCaseSize * 18;
        int rectHeight = currentCaseSize * 18;
        int margin_tile_width = rectWidth / 37;
        int margin_tile_height = rectHeight / 37;
        int tile_size_width = margin_tile_width * 3;
        int tile_size_height = margin_tile_height * 3;
        
        int px, py, wallWidth, wallHeight;

        if (preview.getOrientation() == WallPreview.Orientation.HORIZONTAL) {
            int wallRow = (line+1) / 2;
            px = boardX + ((col+1)*rectWidth) / 37 + (col * (3*rectWidth))/37;
            py = boardY + ((wallRow)*rectHeight) / 37 + (wallRow * (3* rectWidth))/37;
            wallWidth = (tile_size_width * 2) + margin_tile_width;
            wallHeight = margin_tile_height;

        } else {
            int wallRow = line / 2;
            px = boardX + ((col)*rectWidth) / 37 + (col * (3*rectWidth))/37;
            py = boardY + ((wallRow+1)*rectHeight) / 37 + (wallRow * (3* rectWidth))/37;
            wallWidth = margin_tile_height;
            wallHeight = (tile_size_width * 2) + margin_tile_width;
        }

        g2d.setColor(new Color(220, 180, 0, 150)); // yellow
        g2d.fillRect(px, py, wallWidth, wallHeight);

        Stroke original = g2d.getStroke();
        g2d.setColor(new Color(220, 180, 0, 230));
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawRect(px, py, wallWidth, wallHeight);
        g2d.setStroke(original);
    }

    private void draw_player(Graphics2D g2d, int boardX, int boardY, int line, int col, Color color) {
        if (line < 0 || line > 8 || col < 0 || col > 8) {
            return; // invalid position
        }
        int currentCaseSize = gameBoard.getcaseSize();
        int rectWidth = currentCaseSize * 18;
        int rectHeight = currentCaseSize * 18;
        int margin_tile_width = rectWidth / 37;
        int margin_tile_height = rectHeight / 37;
        int tile_size_width = margin_tile_width * 3;
        int tile_size_height = margin_tile_height * 3;

        Color original = g2d.getColor();

        int posX = boardX + ((col+1)*rectWidth) / 37 + (col * (3*rectWidth))/37;
        int posY = boardY + ((line+1)*rectHeight) / 37 + (line * (3* rectWidth))/37;

        g2d.setColor(color);
        g2d.fillOval(posX, posY, tile_size_width, tile_size_height);
        g2d.setColor(original);

    }

    private void draw_player_preview(Graphics2D g2d, int boardX, int boardY, int line, int col){
        if (line < 0 || line > 8 || col < 0 || col > 8) {
            return; // invalid position
        }
        int currentCaseSize = gameBoard.getcaseSize();
        int rectWidth = currentCaseSize * 18;
        int rectHeight = currentCaseSize * 18;
        int margin_tile_width = rectWidth / 37;
        int margin_tile_height = rectHeight / 37;
        int tile_size_width = margin_tile_width * 3;
        int tile_size_height = margin_tile_height * 3;

        int posX = boardX + ((col+1)*rectWidth) / 37 + (col * (3*rectWidth))/37;
        int posY = boardY + ((line+1)*rectHeight) / 37 + (line * (3* rectWidth))/37;

        Color original = g2d.getColor();
        g2d.setColor(Color.GRAY);
        g2d.fillOval(posX+(tile_size_width/4), posY+(tile_size_height/4), tile_size_width/2, tile_size_height/2);
        g2d.setColor(original);
    }

    public List<MyButton> getButtons(){
        return buttons;
    }
}
