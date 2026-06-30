package fr.sakura.buildlock;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class LockZoneManager {
    private static final Path FILE = Paths.get("config", "sakura_buildlock_zones.txt");
    private static final Map<String, LockedZone> zones = new LinkedHashMap<>();

    public static Collection<LockedZone> all() {
        return zones.values();
    }

    public static boolean exists(String name) {
        return zones.containsKey(name.toLowerCase());
    }

    public static void add(LockedZone zone) {
        zones.put(zone.name.toLowerCase(), zone);
        save();
    }

    public static boolean remove(String name) {
        boolean removed = zones.remove(name.toLowerCase()) != null;
        if (removed) save();
        return removed;
    }

    public static void load() {
        zones.clear();
        if (!Files.exists(FILE)) return;
        try (BufferedReader reader = Files.newBufferedReader(FILE)) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    try {
                        LockedZone zone = LockedZone.deserialize(line);
                        zones.put(zone.name.toLowerCase(), zone);
                    } catch (Exception ignored) {}
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (BufferedWriter writer = Files.newBufferedWriter(FILE)) {
                for (LockedZone zone : zones.values()) {
                    writer.write(zone.serialize());
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
