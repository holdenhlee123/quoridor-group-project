
public class AITestScript {
	private static final int TRIALS = 50;
	
	
	public static void main(String[] args) {
		try {
			for(int ai1 = 3; ai1 < 4; ai1++) {
				for(int ai2 = 3; ai2 < 4; ai2++) {
					Main_AIvsAI_test.main(new String[]{Integer.toString(ai1), Integer.toString(ai2), Integer.toString(TRIALS)});
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

	}	
}
