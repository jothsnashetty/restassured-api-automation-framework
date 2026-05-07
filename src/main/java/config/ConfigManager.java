package config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class ConfigManager {
    private static final Logger log = LogManager.getLogger(ConfigManager.class);
    private static Properties properties;
    private static final String CONFIG_FILE_PATH = "src/test/resources/config.properties";

    static {
        loadProperties();
    }

    private static void loadProperties() {
        properties = new Properties();
        try {
            FileInputStream file = new FileInputStream(CONFIG_FILE_PATH);
            properties.load(file);
            file.close();
            log.info("Configuration loaded successfully");
        } catch (IOException e) {
            log.error("Failed to load configuration: " + e.getMessage());
            throw new RuntimeException("Failed to load configuration", e);
        }
    }

    public static String getProperty(String key) {
        String value = properties.getProperty(key);
        if (value == null) {
            log.warn("Property '{}' not found in configuration", key);
        }
        return value;
    }

    public static String getBaseUrl() {
        return getProperty("base.url");
    }

    public static String getEnvironment() {
        return getProperty("environment");
    }

    public static int getRequestTimeout() {
        return Integer.parseInt(getProperty("request.timeout"));
    }

    public static boolean isRetryEnabled() {
        return Boolean.parseBoolean(getProperty("retry.enabled"));
    }

    public static int getMaxRetryAttempts() {
        return Integer.parseInt(getProperty("retry.max.attempts"));
    }
}