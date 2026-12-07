package com.moneyworks4me.utils;

/** Parses amounts shown on the site: "26.21 Lakhs", "7.64 Crores", "₹2,575", "12.47%", "3,000 (60.0%)". */
public final class NumberUtils {

    private NumberUtils() { }

    public static double parseAmount(String text) {
        if (text == null) return 0;
        String t = text.replace(' ', ' ').trim();
        // keep only the first number (e.g. "3,000 (60.0%)" -> 3000)
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("-?[\\d,]+(\\.\\d+)?").matcher(t);
        if (!m.find()) return 0;
        double value = Double.parseDouble(m.group().replace(",", ""));
        String lower = t.toLowerCase();
        if (lower.matches(".*\\b(crore|crores|cr)\\b.*")) value *= 1_00_00_000;
        else if (lower.matches(".*\\b(lakh|lakhs|lac|l)\\b.*")) value *= 1_00_000;
        else if (lower.matches(".*\\d\\s*k\\b.*")) value *= 1_000;
        return value;
    }

    /** True if actual is within tolerancePercent % of expected. */
    public static boolean closeTo(double actual, double expected, double tolerancePercent) {
        if (expected == 0) return Math.abs(actual) < 0.0001;
        return Math.abs(actual - expected) / Math.abs(expected) * 100 <= tolerancePercent;
    }
}
