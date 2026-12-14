package rbasamoyai.escalated.config;

import net.fabricmc.loader.api.FabricLoader;
import rbasamoyai.escalated.CreateEscalated;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Stands in for the original NeoForge server config. Read once at startup from {@code config/escalated.properties};
 * the values are not sent from the server to clients.
 */
public final class EscalatedConfig {

    public static int maxWalkwayLength = 128;
    public static int maxEscalatorHeight = 32;
    public static int maxWalkwayWidth = 10;
    public static int maxEscalatorWidth = 10;
    public static boolean divingBootsPreventWalkwayMotion = false;

    public static void load() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("escalated.properties");
        Properties properties = new Properties();
        try {
            if (Files.exists(path)) {
                try (Reader reader = Files.newBufferedReader(path)) {
                    properties.load(reader);
                }
            }
            maxWalkwayLength = number(properties, "maxWalkwayLength", maxWalkwayLength, 3, 1024);
            maxEscalatorHeight = number(properties, "maxEscalatorHeight", maxEscalatorHeight, 2, 1024);
            maxWalkwayWidth = number(properties, "maxWalkwayWidth", maxWalkwayWidth, 1, 256);
            maxEscalatorWidth = number(properties, "maxEscalatorWidth", maxEscalatorWidth, 1, 256);
            divingBootsPreventWalkwayMotion = Boolean.parseBoolean(properties.getProperty(
                    "divingBootsPreventWalkwayMotion", String.valueOf(divingBootsPreventWalkwayMotion)));
            properties.setProperty("divingBootsPreventWalkwayMotion", String.valueOf(divingBootsPreventWalkwayMotion));
            try (Writer writer = Files.newBufferedWriter(path)) {
                properties.store(writer, "Create: Escalated (lengths, heights and widths in blocks)");
            }
        } catch (IOException e) {
            CreateEscalated.LOGGER.warn("Could not read or write {}", path, e);
        }
    }

    private static int number(Properties properties, String key, int fallback, int min, int max) {
        int value = fallback;
        try {
            value = Math.clamp(Integer.parseInt(properties.getProperty(key, String.valueOf(fallback)).trim()), min, max);
        } catch (NumberFormatException e) {
            CreateEscalated.LOGGER.warn("Ignoring non-numeric config value for {}", key);
        }
        properties.setProperty(key, String.valueOf(value));
        return value;
    }

    private EscalatedConfig() {}

}
