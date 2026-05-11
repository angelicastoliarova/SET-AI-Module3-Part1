package com.epam.setai.module3.config;

import io.github.cdimascio.dotenv.Dotenv;

public final class AppConfig {

    private static final Dotenv DOTENV = Dotenv.configure().ignoreIfMissing().load();

    private AppConfig() {}

    public static String get(String key, String defaultValue) {
        String property = System.getProperty(key);
        if (property != null && !property.isBlank()) return normalize(property);

        String env = System.getenv(key);
        if (env != null && !env.isBlank()) return normalize(env);

        String dotenv = DOTENV.get(key);
        if (dotenv != null && !dotenv.isBlank()) return normalize(dotenv);

        return defaultValue;
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        return Boolean.parseBoolean(get(key, String.valueOf(defaultValue)));
    }

    private static String normalize(String value) {
        String normalized = value.trim();
        if ((normalized.startsWith("\"") && normalized.endsWith("\""))
                || (normalized.startsWith("'") && normalized.endsWith("'"))) {
            normalized = normalized.substring(1, normalized.length() - 1).trim();
        }
        return normalized;
    }
}
