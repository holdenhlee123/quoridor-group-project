package Structures;

import java.io.Serializable;

public abstract class Turn implements Serializable {
  protected int line, column;
  protected int type;
  private static final long serialVersionUID = 6969;
  // 0 = move, 1 = wall placement

  public Turn(int l, int c) {
    this.line = l;
    this.column = c;
  }

  public int getLine() {
    return this.line;
  }

  public int getColumn() {
    return this.column;
  }

  public boolean isMove() {
    return type == 0;
  }

  public boolean isWallPlacement() {
    return type == 1;
  }
}
