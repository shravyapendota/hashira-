import java.io.*;
import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;

public class LagrangeInterpolator {
    static class Point {
        BigInteger x, y;

        Point(BigInteger x, BigInteger y) {
            this.x = x;
            this.y = y;
        }
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.out.println("Usage: java LagrangeInterpolator <jsonFile>");
            return;
        }

        String jsonFilePath = args[0];
        List<Point> points = parseJsonCustom(jsonFilePath);

        BigInteger constant = lagrangeConstant(points);
        System.out.println("Constant term: " + constant.toString());
    }

    // Custom parser for your test case format
    static List<Point> parseJsonCustom(String fileName) throws Exception {
        List<Point> points = new ArrayList<>();
        String jsonStr = Files.readString(Paths.get(fileName));
        jsonStr = jsonStr.replaceAll("[\\n\\r]", "").trim();

        // Split by top-level keys (brute force approach, not general JSON)
        String[] entries = jsonStr.split("\\},");
        for (String entry : entries) {
            if (entry.contains("\"keys\""))
                continue; // skip metadata
            if (!entry.contains("{"))
                continue;

            // Extract x index
            String keyPart = entry.split(":\\s*\\{")[0]
                    .replaceAll("[^0-9]", "").trim();
            if (keyPart.isEmpty())
                continue;
            BigInteger x = new BigInteger(keyPart);

            // Extract base and value
            String baseStr = entry.replaceAll(".*\"base\"\\s*:\\s*\"(\\d+)\".*", "$1");
            String valStr = entry.replaceAll(".*\"value\"\\s*:\\s*\"([0-9A-Za-z]+)\".*", "$1");

            int base = Integer.parseInt(baseStr);
            BigInteger y = new BigInteger(valStr, base);

            points.add(new Point(x, y));
        }
        return points;
    }

    static BigInteger lagrangeConstant(List<Point> pts) {
        int n = pts.size();
        BigInteger result = BigInteger.ZERO;
        for (int i = 0; i < n; i++) {
            BigInteger numerator = pts.get(i).y;
            BigInteger denominator = BigInteger.ONE;
            for (int j = 0; j < n; j++) {
                if (j != i) {
                    denominator = denominator.multiply(pts.get(i).x.subtract(pts.get(j).x));
                }
            }
            BigInteger basisNum = BigInteger.ONE;
            for (int j = 0; j < n; j++) {
                if (j != i) {
                    basisNum = basisNum.multiply(pts.get(j).x.negate());
                }
            }
            BigInteger term = numerator.multiply(basisNum).divide(denominator);
            result = result.add(term);
        }
        return result;
    }
}
