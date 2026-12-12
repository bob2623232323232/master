package com.sixbell.toppayer;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Turns a server message such as "Steve paid you $5K." into a name and an amount. */
public final class PaymentParser {
    public record Payment(String name, double amount) {}

    private static final String NAME = "(?<name>\\.?[A-Za-z0-9_]{3,16})";
    private static final String AMOUNT = "\\$?(?<amount>\\d[\\d,]*(?:\\.\\d+)?[KkMmBbTt]?)";

    /** Returns null if the message is not a payment to you. */
    public static Payment parse(String message, List<String> patterns) {
        String text = message.replaceAll("§.", "").trim();
        for (String template : patterns) {
            // Anchored at the start so another player can't fake a payment by typing it in chat.
            String regex = "^" + Pattern.quote(template)
                    .replace("{name}", "\\E" + NAME + "\\Q")
                    .replace("{amount}", "\\E" + AMOUNT + "\\Q");
            try {
                Matcher m = Pattern.compile(regex, Pattern.CASE_INSENSITIVE).matcher(text);
                if (m.find()) {
                    return new Payment(m.group("name"), number(m.group("amount")));
                }
            } catch (IllegalArgumentException e) {
                // A pattern without {name} or {amount}, or a bad number: skip it.
            }
        }
        return null;
    }

    static double number(String raw) {
        String s = raw.replace(",", "").toUpperCase(Locale.ROOT);
        int power = "KMBT".indexOf(s.charAt(s.length() - 1)) + 1;
        if (power > 0) s = s.substring(0, s.length() - 1);
        return Double.parseDouble(s) * Math.pow(1000, power);
    }

    public static String format(double amount) {
        String[] units = {"", "K", "M", "B", "T"};
        int i = 0;
        while (amount >= 1000 && i < units.length - 1) {
            amount /= 1000;
            i++;
        }
        String s = String.format(Locale.ROOT, "%.2f", amount).replaceAll("\\.?0+$", "");
        return "$" + s + units[i];
    }
}
