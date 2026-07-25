package com.example.qatests.utils;

import com.example.qatests.config.LogLevel;
import io.restassured.RestAssured;
import io.restassured.config.LogConfig;

// Убрали Log4j, чтобы не было проблем с зависимостями.
// Для настройки RestAssured достаточно System.out.
public class LoggingConfigurator {

    private static boolean initialized = false;

    public static void configureGlobalLogging(LogLevel defaultLevel) {
        // 1. Защита от повторной инициализации (чтобы не запускался 50 раз на 50 тестах)
        if (initialized) {
            return;
        }

        // 2. Определяем итоговый уровень: приоритет у переменной окружения, иначе — дефолт из кода
        LogLevel effectiveLevel = defaultLevel;
        String envVar = System.getenv("TEST_LOG_LEVEL");

        if (envVar != null && !envVar.isBlank()) {
            try {
                effectiveLevel = LogLevel.valueOf(envVar.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                // Если в CI передали ерунду, оставляем дефолт и пишем в консоль, чтобы было видно ошибку настройки
                System.out.println("[LOG CONFIG] ERROR: Invalid TEST_LOG_LEVEL='" + envVar + "'. Falling back to default: " + defaultLevel);
            }
        } else {
            // Если переменной нет (запуск в IntelliJ IDEA), используем то, что передали в методе
            System.out.println("[LOG CONFIG] Running in local mode. Using default level: " + effectiveLevel);
        }

        // 3. Настраиваем RestAssured ОДИН РАЗ на основе effectiveLevel
        LogConfig logConfig;

        switch (effectiveLevel) {
            case OFF:
                logConfig = new LogConfig();
                break;

            case STATUS:
                // Логируем только если тест упал, и только URL + метод
                logConfig = new LogConfig()
                        .enableLoggingOfRequestAndResponseIfValidationFails();
                break;

            case ALL:
                // Полный лог при падении: заголовки, тело, куки
                logConfig = new LogConfig()
                        .enableLoggingOfRequestAndResponseIfValidationFails()
                        // ВАЖНО: скрываем токены даже в режиме ALL
                        .blacklistDefaultSensitiveHeaders()
                        .blacklistHeader("X-API-Key");
                break;

            default:
                logConfig = new LogConfig();
        }

        // 4. Применяем конфиг к RestAssured
        RestAssured.config = RestAssured.config().logConfig(logConfig);
        initialized = true;
        System.out.println("[LOG CONFIG] Global logging configured. Effective level: " + effectiveLevel);
    }
}
