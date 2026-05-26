package Structures;

import java.io.Serializable;
import java.util.Objects;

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
  
  @Override 
  public boolean equals(Object o) {
	  if(!(o instanceof Turn))
		  return false;
	  
	  Turn ot = (Turn) o;
	  if(this.line == ot.line
	  && this.column == ot.column
	  && this.type == ot.type)
		  return true;
	  else
		  return false;
  }

  @Override
  public int hashCode() {
    return Objects.hash(line, column, type);
  }
}
