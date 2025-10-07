import java.util.*;
import java.util.concurrent.*;

public class Main {
    public static final Map<Integer, Integer> sizeToFreq = new HashMap<>();

    public static void main(String[] agrs) throws InterruptedException, ExecutionException {
        Thread findMaxRCount = new FindMaxRCountTask();
        findMaxRCount.start();

        final ExecutorService threadPool = Executors.newFixedThreadPool(1000);
        final List<Future<?>> tasks = new ArrayList<>();

        Runnable countNumberOfR = () -> {
            String rote = generateRoute("RLRFR", 100);
            int RCounter = countSimbolCount('R', rote);
            synchronized (sizeToFreq) {
                if (!sizeToFreq.containsKey(RCounter)) {
                    sizeToFreq.put(RCounter, 1);
                } else {
                    sizeToFreq.put(RCounter, sizeToFreq.get(RCounter) + 1);
                }
                sizeToFreq.notify();
            }
        };

        for (int i = 0; i < 1000; i++) {
            tasks.add(threadPool.submit(countNumberOfR));
        }

        for (Future<?> task : tasks) {
            task.get();
        }
        findMaxRCount.interrupt();

        threadPool.shutdown();

        int maxRCount = 0;
        List<Integer> RCounts = sizeToFreq.keySet().stream().toList();
        for (Integer counter : RCounts) {
            if (counter > maxRCount) {
                maxRCount = counter;
            }
        }

        System.out.println();
        System.out.println("Самое частое количество повторений " + maxRCount + " (встретилось " + sizeToFreq.get(maxRCount) + " раз)");
        System.out.println("Другие размеры:");

        for (Map.Entry<Integer, Integer> entry : sizeToFreq.entrySet()) {
            if (entry.getKey() == maxRCount) {
                continue;
            }
            System.out.println("- " + entry.getKey() + " (" + entry.getValue() + " раз)");
        }
    }

    public static String generateRoute(String letters, int length) {
        Random random = new Random();
        StringBuilder route = new StringBuilder();
        for (int i = 0; i < length; i++) {
            route.append(letters.charAt(random.nextInt(letters.length())));
        }
        return route.toString();
    }

    public static int countSimbolCount(char simbol, String text) {
        int counter = 0;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == simbol) {
                counter++;
            }
        }

        return counter;
    }
}