package com.donutfx.core;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.regex.*;

/** Whole-line matching only, so "Bob: Steve paid you $1M" typed in chat is rejected. */
public final class PaymentParser {
    public record Payment(String payer, long amount) {}

    private static final String NAME = "(?<name>\\.?[A-Za-z0-9_]{2,16})";
    private static final String AMT = "\\$ ?(?<num>\\d{1,3}(?:,\\d{3})+(?:\\.\\d+)?|\\d+(?:\\.\\d+)?) ?(?<suf>[KMBTkmbt])?";
    private static final Pattern[] PATTERNS = {
        Pattern.compile("^" + NAME + " paid you " + AMT + "\\.?$"),
        Pattern.compile("^You were paid " + AMT + " by " + NAME + "\\.?$")
    };

    public static Optional<Payment> parse(String line) {
        if (line == null) return Optional.empty();
        String s = line.replaceAll("\u00a7.", "").trim();
        for (Pattern p : PATTERNS) {
            Matcher m = p.matcher(s);
            if (!m.matches()) continue;
            long v = amount(m.group("num"), m.group("suf"));
            if (v > 0) return Optional.of(new Payment(m.group("name"), v));
        }
        return Optional.empty();
    }

    /** Accepts "2500000", "2,500,000", "2.5m", "$1B". Returns -1 if invalid. */
    public static long parseAmount(String text) {
        Matcher m = Pattern.compile("^\\$? ?([\\d,]*\\.?\\d+) ?([KMBTkmbt])?$").matcher(text.trim());
        return m.matches() ? amount(m.group(1), m.group(2)) : -1;
    }

    private static long amount(String num, String suf) {
        try {
            long mult = 1;
            if (suf != null) switch (Character.toUpperCase(suf.charAt(0))) {
                case 'K' -> mult = 1_000L;
                case 'M' -> mult = 1_000_000L;
                case 'B' -> mult = 1_000_000_000L;
                case 'T' -> mult = 1_000_000_000_000L;
                default -> {}
            }
            return new BigDecimal(num.replace(",", "")).multiply(BigDecimal.valueOf(mult)).longValueExact();
        } catch (ArithmeticException | NumberFormatException e) {
            return -1;
        }
    }

    public static String format(long v) { return String.format(java.util.Locale.US, "$%,d", v); }
}
