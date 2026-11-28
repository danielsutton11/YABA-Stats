package com.dsuttz.yaba.collect;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Works out a racket's daily value from Torn's reward text: cash rewards ("$100,000,000") are their own value;
 * item rewards ("10x Xanax", "10 x Xanax daily") are quantity × the item's market value.
 */
public final class RacketValue {

    private static final Pattern CASH = Pattern.compile("\\$\\s?([\\d,]+(?:\\.\\d+)?)\\s*([kmb])?", Pattern.CASE_INSENSITIVE);
    private static final Pattern ITEMS = Pattern.compile(
            "^\\s*([\\d,]+)\\s*x?\\s+(.+?)\\s*(?:daily|per day|each day|a day)?\\s*\\.?\\s*$", Pattern.CASE_INSENSITIVE);

    public record Reward(Long cash, Integer quantity, String item) { }

    private RacketValue() { }

    public static Reward parse(String reward) {
        if (reward == null || reward.isBlank()) return null;
        Matcher c = CASH.matcher(reward);
        if (c.find()) {
            double v = Double.parseDouble(c.group(1).replace(",", ""));
            String unit = c.group(2) == null ? "" : c.group(2).toLowerCase(Locale.ROOT);
            v *= switch (unit) { case "k" -> 1e3; case "m" -> 1e6; case "b" -> 1e9; default -> 1; };
            return new Reward(Math.round(v), null, null);
        }
        Matcher m = ITEMS.matcher(reward);
        if (m.find()) return new Reward(null, Integer.parseInt(m.group(1).replace(",", "")), m.group(2).trim());
        return null;
    }

    /** Daily value in $, or null if it can't be worked out (unknown item / unreadable reward). */
    public static Long value(String reward, Map<String, Long> pricesByLowerName) {
        Reward r = parse(reward);
        if (r == null) return null;
        if (r.cash() != null) return r.cash();
        Long each = price(r.item(), pricesByLowerName);
        return each == null ? null : each * r.quantity();
    }

    /** Item price by name, allowing for plurals ("Xanax", "Small First Aid Kits", "Boxes of Medical Supplies"). */
    static Long price(String item, Map<String, Long> prices) {
        String n = item.toLowerCase(Locale.ROOT).trim();
        if (prices.containsKey(n)) return prices.get(n);
        for (String cand : new String[] {
                n.replaceAll("ies$", "y"), n.replaceAll("es$", ""), n.replaceAll("s$", ""),
                n.replaceFirst("^(\\w+?)es of ", "$1 of "), n.replaceFirst("^(\\w+?)s of ", "$1 of ") }) {
            if (prices.containsKey(cand)) return prices.get(cand);
        }
        return null;
    }
}
