package Structures;

public class Move extends Turn {
  private static final long serialVersionUID = -323792666460072975L;

  public Move(int l, int c) {
    super(l, c);
    this.type = 0;
  }

  @Override
  public String toString() {
    return "Move: (" + line + ", " + column + ")";
  }
}
