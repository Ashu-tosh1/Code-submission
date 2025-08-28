import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // Decode both testcases and compute secret
        computeSecret("testcase1.json");
        System.out.println("---------------------------");
        computeSecret("testcase2.json");
    }

    private static void computeSecret(String fileName) {
        try {
            System.out.println("Reading: " + fileName);

            String content = new String(Files.readAllBytes(Paths.get(fileName)));
            content = content.replaceAll("\\s+", ""); // remove whitespace

            int n = getIntBetween(content, "\"n\":", ",");
            int k = getIntBetween(content, "\"k\":", "}");

            System.out.println("n = " + n);
            System.out.println("k = " + k);

            // Collect (x, y) pairs
            List<Integer> xs = new ArrayList<>();
            List<BigInteger> ys = new ArrayList<>();

            for (int i = 1; i <= n; i++) {
                String key = "\"" + i + "\":{";
                int start = content.indexOf(key);
                if (start == -1) continue; // skip missing keys

                int base = getIntBetween(content.substring(start), "\"base\":\"", "\"");
                String valStr = getStringBetween(content.substring(start), "\"value\":\"", "\"");

                BigInteger y = new BigInteger(valStr, base);

                xs.add(i);
                ys.add(y);

                System.out.println("x = " + i + ", y = " + y + " (base " + base + ")");
            }

            // Use first k points to reconstruct secret
            BigInteger secret = lagrangeInterpolationAtZero(xs, ys, k);
            System.out.println("Secret c = " + secret);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Lagrange interpolation at x=0
    private static BigInteger lagrangeInterpolationAtZero(List<Integer> xs, List<BigInteger> ys, int k) {
        BigInteger result = BigInteger.ZERO;

        for (int i = 0; i < k; i++) {
            BigInteger xi = BigInteger.valueOf(xs.get(i));
            BigInteger yi = ys.get(i);

            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;

            for (int j = 0; j < k; j++) {
                if (i == j) continue;

                BigInteger xj = BigInteger.valueOf(xs.get(j));

                numerator = numerator.multiply(xj.negate()); // -xj
                denominator = denominator.multiply(xi.subtract(xj));
            }

            // term = yi * (numerator / denominator)
            BigInteger term = yi.multiply(numerator).divide(denominator);
            result = result.add(term);
        }

        return result;
    }

    // --- Helpers ---
    private static int getIntBetween(String text, String start, String end) {
        String sub = getStringBetween(text, start, end);
        return Integer.parseInt(sub);
    }

    private static String getStringBetween(String text, String start, String end) {
        int s = text.indexOf(start) + start.length();
        int e = text.indexOf(end, s);
        return text.substring(s, e);
    }
}
