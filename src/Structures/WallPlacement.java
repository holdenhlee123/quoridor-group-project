package Structures;

public class WallPlacement extends Turn{	
	int type = 1; //0 = move, 1 = wall placement
	public WallPlacement(int l, int c) {
		super(l, c);
	}
}
