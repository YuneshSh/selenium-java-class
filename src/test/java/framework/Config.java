package framework;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Reads settings in this order (first one wins):
 *   1. a JVM system property      mvn test -Dbrowser=firefox
 *   2. an environment variable    BROWSER=firefox mvn test
 *   3. src/test/resources/config.properties
 * Lesson 00b explains why tests never hard-code URLs or browsers.
 */
public final class Config {

    private static final Properties FILE = new Properties();

    static {
        try (InputStream in = Config.class.getResourceAsStream("/config.properties")) {
            if (in != null) FILE.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read config.properties", e);
        }
    }

    private Config() {
    }

    public static String get(String key) {
        String value = System.getProperty(key);
        if (blank(value)) value = System.getenv(key.replaceAll("([a-z])([A-Z])", "$1_$2").replace('.', '_').toUpperCase());
        if (blank(value)) value = FILE.getProperty(key, "");
        return value.trim();
    }

    public static String browser() {
        return get("browser").toLowerCase();
    }

    public static boolean headless() {
        return !"false".equalsIgnoreCase(get("headless"));
    }

    public static int timeoutSeconds() {
        return Integer.parseInt(get("timeout"));
    }

    public static String gridUrl() {
        return get("gridUrl");
    }

    private static boolean blank(String s) {
        return s == null || s.isBlank();
    }
}
