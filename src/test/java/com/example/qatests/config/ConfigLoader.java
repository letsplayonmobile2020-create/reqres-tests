package com.example.qatests.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigLoader {
    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input = ConfigLoader.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (input == null) {
                throw new IllegalStateException("application.properties not found in classpath");
            }
            PROPERTIES.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load configuration", e);
        }
    }

    // --- Reqres ---
    public static String getReqresBaseUri() {
        String env = System.getenv("REQRES_BASE_URI");
        if (env != null && !env.isBlank()) {
            return env;
        }
        String prop = PROPERTIES.getProperty("reqres.base.uri");
        if (prop == null || prop.isBlank()) {
            throw new IllegalStateException("reqres.base.uri not set and REQRES_BASE_URI env var missing");
        }
        return prop;
    }

    // --- JSONPlaceholder ---
    public static String getPlaceholderBaseUri() {
        String env = System.getenv("PLACEHOLDER_BASE_URI");
        if (env != null && !env.isBlank()) {
            return env;
        }
        String prop = PROPERTIES.getProperty("placeholder.base.uri");
        if (prop == null || prop.isBlank()) {
            throw new IllegalStateException("placeholder.base.uri not set and PLACEHOLDER_BASE_URI env var missing");
        }
        return prop;
    }

    public static int getRequestTimeoutMs() {
        return Integer.parseInt(PROPERTIES.getProperty("request.timeout.ms", "5000"));
    }

    public static int getResponseTimeoutMs() {
        return Integer.parseInt(PROPERTIES.getProperty("response.timeout.ms", "10000"));
    }

    /**
     * ЕДИНЫЙ МЕТОД ДЛЯ ПОЛУЧЕНИЯ КЛЮЧА.
     * Приоритет: Переменная окружения (имя передано в аргументе) > Значение из properties.
     */
    public static String getApiKey(String envVarName) {
        // 1. Пробуем взять из переменной окружения
        String envKey = System.getenv(envVarName);
        if (envKey != null && !envKey.isBlank()) {
            return envKey;
        }

        // 2. Если нет, берем из конфига (fallback)
        // Можно сделать маппинг: если envVarName="REQRES_API_KEY", берем ключ "api.key.default"
        // Для простоты пока берем общий ключ, либо можно усложнить логику маппинга
        return PROPERTIES.getProperty("api.key.default", "");
    }
}