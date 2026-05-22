package Structures;

public class EvaluatedTurn implements Comparable<EvaluatedTurn>{
	Turn turn;
	int value;
	
	public EvaluatedTurn(Turn t, int v) {
		this.turn = t;
		this.value = v;
	}
	
	public Turn turn() {
		return this.turn;
	}
	
	public int value() {
		return this.value;
	}

	@Override
	public int compareTo(EvaluatedTurn o) {
		if(this.value() < o.value())
			return -1;
		else if (this.value() > o.value())
			return 1;
		else
			return 0;
	}
	
	@Override
	public String toString() {
		return this.turn.toString() + " (" + this.value + ")";
	}
}
