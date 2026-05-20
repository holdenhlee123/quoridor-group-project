package AI;


public class Outil {
    public static int getLogicalDepth(int width, int time_limit) {
        return (int) Math.floor(customLog(width, 50*time_limit));//95?
    }

    private static double customLog(double base, double logNumber) {
    return Math.log(logNumber) / (Math.log(base));
}
}





