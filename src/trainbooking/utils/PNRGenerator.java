package trainbooking.utils;

import java.util.Random;

public class PNRGenerator {

    public static String generate() {
        Random random = new Random();
        long timestamp = System.currentTimeMillis() % 100000L;
        int randomPart = random.nextInt(90000) + 10000;
        return "PNR" + timestamp + randomPart;
    }
}
