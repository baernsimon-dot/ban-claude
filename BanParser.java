package dev.bantracker;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Erkennt Ban-Nachrichten und liest die Restdauer aus. */
public final class BanParser {
    private static final Pattern IS_BAN = Pattern.compile(
            "\\b(banned|ban|bann|gebannt|gesperrt|blacklisted)\\b", Pattern.CASE_INSENSITIVE);

    // Vanilla: "Your ban will be removed on 2026-12-20 at 10:00:00 +0100"
    private static final Pattern DATE = Pattern.compile(
            "(\\d{4}-\\d{2}-\\d{2}) at (\\d{2}:\\d{2}:\\d{2}) ([+-]\\d{4})");
    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd 'at' HH:mm:ss Z", Locale.ROOT);

    // Hypixel & Co.: "29d 23h 59m 59s", "3 days", "2 Stunden" ...
    private static final Pattern UNIT = Pattern.compile(
            "(\\d+)\\s*(days?|d|hours?|hrs?|h|minutes?|mins?|m|seconds?|secs?|s|tage?n?|stunden?|std|minuten?|sekunden?|sek)(?![a-z])",
            Pattern.CASE_INSENSITIVE);

    private BanParser() {}

    /** @return null wenn kein Bann, sonst Ablaufzeit (ms), PERMANENT oder UNKNOWN. */
    public static Long parse(String text) {
        if (text == null || !IS_BAN.matcher(text).find()) return null;

        Matcher dm = DATE.matcher(text);
        if (dm.find()) {
            try {
                return OffsetDateTime.parse(dm.group(), DATE_FMT).toInstant().toEpochMilli();
            } catch (Exception ignored) {}
        }

        String lower = text.toLowerCase(Locale.ROOT);
        if (lower.contains("permanent") || lower.contains("dauerhaft") || lower.contains("permanently")) {
            return BanStore.PERMANENT;
        }

        long seconds = 0;
        Matcher um = UNIT.matcher(text);
        while (um.find()) {
            long n = Long.parseLong(um.group(1));
            String u = um.group(2).toLowerCase(Locale.ROOT);
            if (u.startsWith("std") || u.startsWith("stunde") || u.startsWith("h")) seconds += n * 3600;
            else if (u.equals("s") || u.startsWith("sec") || u.startsWith("sek")) seconds += n;
            else if (u.startsWith("mi") || u.equals("m")) seconds += n * 60;
            else if (u.startsWith("d") || u.startsWith("t")) seconds += n * 86400;
        }
        if (seconds > 0) return System.currentTimeMillis() + seconds * 1000;

        return BanStore.UNKNOWN;
    }
}
