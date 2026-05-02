package Global;

public class PlayerConfig {
    private String player1Name = "Player 1";
    private String player2Name = "Player 2";
    private int player1Type = 0; // human = 0 
    private int player2Type = 0; // IA : random 1, easy 2, medium 3, hard 4

    public String getPlayer1Name() { return player1Name; }
    public String getPlayer2Name() { return player2Name; }
    public int getPlayer1Type() { return player1Type; }
    public int getPlayer2Type() { return player2Type; }

    public void setPlayer1Name(String name) { this.player1Name = name; }
    public void setPlayer2Name(String name) { this.player2Name = name; }
    public void setPlayer1Type(int type) { this.player1Type = type; }
    public void setPlayer2Type(int type) { this.player2Type = type; }
}