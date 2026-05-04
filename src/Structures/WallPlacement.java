package Structures;

public class WallPlacement extends Turn{
	public WallPlacement(int l, int c) {
		super(l, c);
		this.type = 1;
	}
	
	@Override
	public String toString() {
		return "Wall placement: (" + line + ", " + column + ")";
	}
}
