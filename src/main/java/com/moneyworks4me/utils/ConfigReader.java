package com.moneyworks4me.utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/** Reads config.properties. A -Dkey=value system property overrides the file value. */
public final class ConfigReader {

    private static final String CONFIG_PATH = "src/test/resources/config/config.properties";
    private static final Properties PROPS = new Properties();

    static {
        try (FileInputStream fis = new FileInputStream(CONFIG_PATH)) {
            PROPS.load(fis);
        } catch (IOException e) {
            throw new RuntimeException("Unable to load " + CONFIG_PATH, e);
        }
    }

    private ConfigReader() { }

    public static String get(String key) {
        return System.getProperty(key, PROPS.getProperty(key));
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key).trim());
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key).trim());
    }

    /** Reads secrets (username/password) from environment variables only. */
    public static String getEnv(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Environment variable " + name + " is not set");
        }
        return value;
    }
}
