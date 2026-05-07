package Structures;

public class PriorityPosition implements Comparable<PriorityPosition>{
    public int l; //line
    public int c; //column
    public int distance;
    public int heuristic;
    public int priority;

    //idea: give it both distance and heuristic, it sorts by first distance, 
    //but if distance is the same sort by heuristic
    
    public PriorityPosition(int l, int c, int d, int h){
        this.l = l;
        this.c = c;
        this.distance = d;
        this.heuristic = h;
        this.priority = d + h;
    }
    
    public PriorityPosition(int l, int c, int p){
        this.l = l;
        this.c = c;
        this.distance = 0;
        this.heuristic = p;
        this.priority = p;
    }
     

	@Override
	//A* deviens plus efficace dans ce cas quand on trie primièrement par le priorité, puis par l'heuristique
	public int compareTo(PriorityPosition o) {
		if(this.priority < o.priority) return -1;
		else if(this.priority > o.priority) return 1;
		else{ //this.distance == o.distance
			if(this.heuristic < o.heuristic) return -1;
			else if(this.heuristic > o.heuristic) return 1;
			else return 0;
		}
	}
}
