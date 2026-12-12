package dev.bantracker;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public final class BanStore {
    public static final long PERMANENT = -1L;
    public static final long UNKNOWN = 0L;

    public static final class Entry {
        public long expiresAt;
        public Entry() {}
        public Entry(long expiresAt) { this.expiresAt = expiresAt; }
    }

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("bantracker.json");
    private static Map<String, Entry> bans = new LinkedHashMap<>();

    private BanStore() {}

    public static String normalize(String address) {
        if (address == null) return "";
        String a = address.trim().toLowerCase();
        if (a.endsWith(":25565")) a = a.substring(0, a.length() - 6);
        while (a.endsWith(".")) a = a.substring(0, a.length() - 1);
        return a;
    }

    public static synchronized void load() {
        if (!Files.exists(FILE)) return;
        try (Reader r = Files.newBufferedReader(FILE)) {
            Map<String, Entry> m = GSON.fromJson(r, new TypeToken<LinkedHashMap<String, Entry>>() {}.getType());
            if (m != null) bans = m;
        } catch (Exception e) {
            System.err.println("[BanTracker] Konnte bantracker.json nicht lesen: " + e);
        }
    }

    private static synchronized void save() {
        try (Writer w = Files.newBufferedWriter(FILE)) {
            GSON.toJson(bans, w);
        } catch (Exception e) {
            System.err.println("[BanTracker] Konnte bantracker.json nicht schreiben: " + e);
        }
    }

    public static synchronized void put(String address, long expiresAt) {
        bans.put(normalize(address), new Entry(expiresAt));
        save();
    }

    public static synchronized void remove(String address) {
        if (bans.remove(normalize(address)) != null) save();
    }

    /** Liefert den aktiven Bann oder null (abgelaufene Banne werden entfernt). */
    public static synchronized Entry get(String address) {
        String key = normalize(address);
        Entry e = bans.get(key);
        if (e == null) return null;
        if (e.expiresAt > 0 && e.expiresAt <= System.currentTimeMillis()) {
            bans.remove(key);
            save();
            return null;
        }
        return e;
    }

    public static String describe(Entry e) {
        if (e.expiresAt == PERMANENT) return "Gebannt - permanent";
        if (e.expiresAt == UNKNOWN) return "Gebannt - Dauer unbekannt";
        long s = Math.max(0, (e.expiresAt - System.currentTimeMillis()) / 1000);
        long d = s / 86400, h = (s % 86400) / 3600, m = (s % 3600) / 60, sec = s % 60;
        StringBuilder sb = new StringBuilder("Gebannt - noch ");
        if (d > 0) sb.append(d).append("d ");
        if (d > 0 || h > 0) sb.append(h).append("h ");
        if (d > 0 || h > 0 || m > 0) sb.append(m).append("m");
        if (d == 0 && h == 0) sb.append(m > 0 ? " " : "").append(sec).append("s");
        return sb.toString().trim();
    }
}
