package Structures;

public class Move extends Turn{	
	public Move(int l, int c) {
		super(l, c);
		this.type = 0;
	}
	
	@Override
	public String toString() {
		return "Move: (" + line + ", " + column + ")";
	}
}
