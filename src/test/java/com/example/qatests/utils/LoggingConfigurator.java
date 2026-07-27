package com.example.qatests.utils;

import com.example.qatests.config.LogLevel;
import io.restassured.RestAssured;
import io.restassured.config.LogConfig;

/**
 * Утилита для централизованной настройки логирования запросов/ответов в RestAssured.
 * <p>
 * Класс решает сразу несколько задач:
 * <ul>
 *     <li>гибкое управление детализацией логов через переменную окружения {@code TEST_LOG_LEVEL}
 *         (удобно для CI/CD: в пайплайне — минимум логов, локально — максимум);</li>
 *     <li>защита чувствительных данных (API‑ключи, токены) даже в режиме полного логирования;</li>
 *     <li>однократная инициализация конфигурации (защита от перезаписи при множественных тестах);</li>
 *     <li>понятные сообщения о режиме работы — полезно при разборе падений в CI и на собеседованиях.</li>
 * </ul>
 * <p>
 * Используется в базовом тестовом классе (например, {@link com.example.qatests.tests.BaseReqresTest})
 * через вызов {@link #configureGlobalLogging(LogLevel)} в методе с аннотацией {@code @BeforeAll}.
 *
 * @author Команда проекта reqres-tests
 * @version 1.0
 * @since 1.0
 */
public class LoggingConfigurator {

    /**
     * Флаг, отслеживающий, была ли уже выполнена настройка логирования.
     * <p>
     * Гарантирует, что конфигурация RestAssured применяется ровно один раз за запуск JVM,
     * даже если метод вызывается многократно из разных тестовых классов.
     */
    private static boolean initialized = false;

    /**
     * Настраивает глобальное логирование запросов и ответов для RestAssured.
     * <p>
     * Логика работы:
     * <ol>
     *     <li>Проверяет флаг {@code initialized}: если конфигурация уже выполнена — метод немедленно завершается.</li>
     *     <li>Определяет эффективный уровень логирования:
     *         <ul>
     *             <li>приоритет у переменной окружения {@code TEST_LOG_LEVEL};</li>
     *             <li>если переменная не задана — используется уровень, переданный в аргументе {@code defaultLevel}.</li>
     *         </ul>
     *     </li>
     *     <li>Формирует объект {@link LogConfig} в зависимости от выбранного уровня:</li>
     *         <ul>
     *             <li>{@code LogLevel.OFF} — логирование отключено;</li>
     *             <li>{@code LogLevel.STATUS} — логируются только URL и HTTP‑метод при падении теста;</li>
     *             <li>{@code LogLevel.ALL} — полный лог (заголовки, тело запроса/ответа, куки) при падении,
     *                 с обязательной маскировкой чувствительных заголовков;</li>
     *             <li>любой другой уровень — логирование отключено (fallback).</li>
     *         </ul>
     *     <li>Применяет конфигурацию к глобальному объекту {@link RestAssured#config}.</li>
     * </ol>
     * <p>
     * В случае некорректного значения переменной окружения выводится понятное сообщение в консоль,
     * чтобы в CI было видно проблему настройки без падения всего пайплайна.
     *
     * @param defaultLevel уровень логирования по умолчанию, используемый, если переменная окружения не задана
     */
    public static void configureGlobalLogging(LogLevel defaultLevel) {
        // Защита от повторной инициализации: конфигурация RestAssured должна быть установлена один раз
        if (initialized) {
            return;
        }

        // Определяем итоговый уровень логирования
        LogLevel effectiveLevel = defaultLevel;
        String envVar = System.getenv("TEST_LOG_LEVEL");

        if (envVar != null && !envVar.isBlank()) {
            try {
                effectiveLevel = LogLevel.valueOf(envVar.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                // Если переменная окружения содержит недопустимое значение, оставляем дефолт
                System.out.println("[LOG CONFIG] ERROR: Invalid TEST_LOG_LEVEL='" + envVar + "'. Falling back to default: " + defaultLevel);
            }
        } else {
            // Локальный запуск (например, в IntelliJ IDEA) — используем уровень по умолчанию
            System.out.println("[LOG CONFIG] Running in local mode. Using default level: " + effectiveLevel);
        }

        // Формируем LogConfig в зависимости от эффективного уровня
        LogConfig logConfig;

        switch (effectiveLevel) {
            case OFF:
                // Логирование полностью отключено
                logConfig = new LogConfig();
                break;

            case STATUS:
                // Логируем только URL и метод HTTP при падении валидации
                logConfig = new LogConfig()
                        .enableLoggingOfRequestAndResponseIfValidationFails();
                break;

            case ALL:
                // Полный лог при падении: заголовки, тела запросов/ответов, куки
                // Обязательно скрываем чувствительные данные
                logConfig = new LogConfig()
                        .enableLoggingOfRequestAndResponseIfValidationFails()
                        // Исключаем стандартные чувствительные заголовки (Cookie, Authorization и т.д.)
                        .blacklistDefaultSensitiveHeaders()
                        // Дополнительно исключаем кастомный заголовок с API‑ключом
                        .blacklistHeader("X-API-Key");
                break;

            default:
                // Неизвестный или неподдерживаемый уровень — отключаем логирование
                logConfig = new LogConfig();
        }

        // Применяем конфигурацию к RestAssured
        RestAssured.config = RestAssured.config().logConfig(logConfig);

        // Фиксируем факт инициализации
        initialized = true;
        System.out.println("[LOG CONFIG] Global logging configured. Effective level: " + effectiveLevel);
    }
}