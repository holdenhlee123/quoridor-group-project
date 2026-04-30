package Structures;

public class Move extends Turn{	
	int type = 0; //0 = move, 1 = wall placement
	public Move(int l, int c) {
		super(l, c);
	}
}
