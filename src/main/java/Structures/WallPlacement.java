package Structures;

public class WallPlacement extends Turn {
  private static final long serialVersionUID = 5354928033527336432L;

  public WallPlacement(int l, int c) {
    super(l, c);
    this.type = 1;
  }

  @Override
  public String toString() {
    return "Wall placement: (" + line + ", " + column + ")";
  }
}
