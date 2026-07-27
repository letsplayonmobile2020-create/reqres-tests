package com.example.qatests.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Утилитарный класс для загрузки и предоставления конфигурационных параметров проекта.
 * <p>
 * Основные возможности:
 * <ul>
 *     <li>Загрузка свойств из файла {@code application.properties} при инициализации класса.</li>
 *     <li>Получение базовых URI для API ReqRes и JSONPlaceholder.</li>
 *     <li>Получение относительных путей к ресурсам (например, путь к пользователям).</li>
 *     <li>Получение таймаутов для запросов и ответов.</li>
 *     <li>Универсальное получение API‑ключей с приоритетом переменных окружения над свойствами.</li>
 * </ul>
 * <p>
 * Класс использует стратегию приоритета значений:
 * <ol>
 *     <li>Переменная окружения (если задана и не пустая).</li>
 *     <li>Значение из {@code application.properties} (fallback).</li>
 * </ol>
 * Это позволяет гибко настраивать тесты в разных окружениях (локально, в CI/CD) без изменения кода.
 *
 * @author Команда проекта reqres-tests
 * @version 1.0
 * @since 1.0
 */
public class ConfigLoader {

    /**
     * Хранилище загруженных свойств конфигурации.
     * <p>
     * Инициализируется один раз при загрузке класса через статический блок.
     */
    private static final Properties PROPERTIES = new Properties();

    /**
     * Статический блок инициализации, выполняемый при первой загрузке класса.
     * <p>
     * Загружает файл {@code application.properties} из classpath и помещает его содержимое
     * в объект {@link #PROPERTIES}.
     * <p>
     * Если файл не найден, выбрасывается {@link IllegalStateException}.
     * При ошибке чтения файла выбрасывается {@link RuntimeException} с причиной {@link IOException}.
     */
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

    /**
     * Возвращает базовый URI для API ReqRes.
     * <p>
     * Стратегия получения значения:
     * <ol>
     *     <li>Проверяется переменная окружения {@code REQRES_BASE_URI}. Если она задана и не пуста — возвращается её значение.</li>
     *     <li>Иначе берётся значение свойства {@code reqres.base.uri} из {@code application.properties}.</li>
     * </ol>
     * Если ни один источник не содержит корректного значения, выбрасывается {@link IllegalStateException}.
     *
     * @return базовый URI API ReqRes
     * @throws IllegalStateException если ни переменная окружения, ни свойство не заданы
     */
    public static String getReqresBaseUri() {
        String env = System.getenv("REQRES_BASE_URI");
        if (env != null && !env.isBlank()) {
            return env;
        }
        String prop = PROPERTIES.getProperty("reqres.base.uri");
        if (prop == null || prop.isBlank()) {
            throw new IllegalStateException(
                    "reqres.base.uri not set and REQRES_BASE_URI env var missing"
            );
        }
        return prop;
    }

    /**
     * Возвращает базовый URI для API JSONPlaceholder.
     * <p>
     * Стратегия получения значения аналогична {@link #getReqresBaseUri()}:
     * переменная окружения {@code PLACEHOLDER_BASE_URI} имеет приоритет над свойством
     * {@code placeholder.base.uri}.
     *
     * @return базовый URI API JSONPlaceholder
     * @throws IllegalStateException если ни переменная окружения, ни свойство не заданы
     */
    public static String getPlaceholderBaseUri() {
        String env = System.getenv("PLACEHOLDER_BASE_URI");
        if (env != null && !env.isBlank()) {
            return env;
        }
        String prop = PROPERTIES.getProperty("placeholder.base.uri");
        if (prop == null || prop.isBlank()) {
            throw new IllegalStateException(
                    "placeholder.base.uri not set and PLACEHOLDER_BASE_URI env var missing"
            );
        }
        return prop;
    }

    /**
     * Возвращает относительный путь к ресурсу пользователей для API JSONPlaceholder.
     * <p>
     * Используется для построения полных URL вида {@code baseURI + usersPath + "/{id}"}.
     * <p>
     * Приоритет источников:
     * <ol>
     *     <li>Переменная окружения {@code PLACEHOLDER_USERS_PATH}.</li>
     *     <li>Свойство {@code placeholder.users.path} из {@code application.properties}.</li>
     * </ol>
     *
     * @return относительный путь к ресурсу пользователей (например, {@code /users})
     * @throws IllegalStateException если значение не найдено ни в одном источнике
     */
    public static String getPlaceholderUsersPath() {
        String env = System.getenv("PLACEHOLDER_USERS_PATH");
        if (env != null && !env.isBlank()) {
            return env;
        }
        String prop = PROPERTIES.getProperty("placeholder.users.path");
        if (prop == null || prop.isBlank()) {
            throw new IllegalStateException(
                    "placeholder.users.path not set and PLACEHOLDER_USERS_PATH env var missing"
            );
        }
        return prop;
    }

    /**
     * Возвращает таймаут ожидания отправки запроса в миллисекундах.
     * <p>
     * Значение берётся из свойства {@code request.timeout.ms}.
     * Если свойство отсутствует, используется значение по умолчанию — {@code 5000} мс.
     *
     * @return таймаут отправки запроса в миллисекундах
     */
    public static int getRequestTimeoutMs() {
        return Integer.parseInt(PROPERTIES.getProperty("request.timeout.ms", "5000"));
    }

    /**
     * Возвращает таймаут ожидания ответа от сервера в миллисекундах.
     * <p>
     * Значение берётся из свойства {@code response.timeout.ms}.
     * Если свойство отсутствует, используется значение по умолчанию — {@code 10000} мс.
     *
     * @return таймаут получения ответа в миллисекундах
     */
    public static int getResponseTimeoutMs() {
        return Integer.parseInt(PROPERTIES.getProperty("response.timeout.ms", "10000"));
    }

    /**
     * Универсальный метод для получения API‑ключа.
     * <p>
     * Позволяет запрашивать ключ по имени переменной окружения.
     * Стратегия поиска:
     * <ol>
     *     <li>Проверяется переменная окружения с именем, переданным в аргументе {@code envVarName}.</li>
     *     <li>Если переменная не задана, используется значение свойства {@code api.key.default}.</li>
     * </ol>
     * <p>
     * Такой подход даёт гибкость при настройке разных ключей для разных API в разных окружениях.
     * В текущей реализации fallback‑значение берётся из общего свойства, но логику можно расширить
     * для маппинга конкретных переменных окружения на отдельные свойства.
     *
     * @param envVarName имя переменной окружения, содержащей API‑ключ
     * @return значение API‑ключа; пустая строка, если ключ не найден
     */
    public static String getApiKey(String envVarName) {
        // 1. Пробуем взять из переменной окружения
        String envKey = System.getenv(envVarName);
        if (envKey != null && !envKey.isBlank()) {
            return envKey;
        }

        // 2. Если нет, берём из конфига (fallback)
        // В текущей реализации используется общий ключ "api.key.default".
        // При необходимости можно усложнить логику маппинга: например,
        // для envVarName="REQRES_API_KEY" брать отдельное свойство.
        return PROPERTIES.getProperty("api.key.default", "");
    }
}