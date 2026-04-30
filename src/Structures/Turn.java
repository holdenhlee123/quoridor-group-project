package Structures;

public abstract class Turn {
	//I think Move and PlaceWall should be subclasses of a class Turn. to be discussed.
	int line, column;
	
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
}
