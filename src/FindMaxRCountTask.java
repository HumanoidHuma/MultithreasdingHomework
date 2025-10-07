import java.util.Map;

public class FindMaxRCountTask extends Thread {
    @Override
    public void run() {
        while (true) {
            if (isInterrupted()) return;

            synchronized (Main.sizeToFreq) {
                try {
                    Main.sizeToFreq.wait();
                    System.out.println("Текущий лидер среди частот. " + getMaxRCount(Main.sizeToFreq) + " повторения");
                } catch (InterruptedException e) {
                    interrupt();
                    System.out.println("Задача подсчета лидера прервана");
                }
            }
        }
    }

    public static int getMaxRCount(Map<Integer, Integer> mapSize) {
        int maxRCount = 0;
        for (Integer count : mapSize.keySet()) {
            if (count > maxRCount) {
                maxRCount = count;
            }
        }

        return maxRCount;
    }
}