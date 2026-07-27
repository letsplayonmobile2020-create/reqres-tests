package com.example.qatests.utils;

/**
 * Утилита для централизованного хранения тестовых данных.
 * <p>
 * Класс реализует одну из ключевых практик:
 * <ul>
 *     <li>единое место хранения тестовых значений — проще поддерживать и менять при рефакторинге;</li>
 *     <li>приоритет переменных окружения над хардкодом — критично для CI/CD (GitHub Actions),
 *         чтобы не хранить чувствительные данные в коде;</li>
 *     <li>дефолтные значения для локального запуска в IntelliJ IDEA — тесты работают «из коробки»
 *         без ручной настройки, но легко переопределяются в пайплайне.</li>
 * </ul>
 * <p>
 * Используется во всех тестовых сценариях (например, {@link com.example.qatests.tests.ReqresSmokeTests}),
 * где требуются учётные данные для авторизации и регистрации.
 *
 * @author Команда проекта reqres-tests
 * @version 1.0
 * @since 1.0
 */
public class TestData {

    /**
     * Email для тестовой авторизации.
     * <p>
     * Логика выбора значения:
     * <ol>
     *     <li>если задана переменная окружения {@code REQRES_TEST_EMAIL} — используется её значение;</li>
     *     <li>иначе — применяется дефолтный email {@code eve.holt@reqres.in}.</li>
     * </ol>
     * Такой подход позволяет запускать одни и те же тесты локально и в CI без изменения кода.
     */
    public static final String EMAIL = System.getenv("REQRES_TEST_EMAIL") != null
            ? System.getenv("REQRES_TEST_EMAIL")
            : "eve.holt@reqres.in";

    /**
     * Пароль для тестовой авторизации.
     * <p>
     * Аналогично {@link #EMAIL}: приоритет у переменной окружения {@code REQRES_TEST_PASSWORD},
     * иначе используется дефолтное значение {@code cityslicka}.
     */
    public static final String PASSWORD = System.getenv("REQRES_TEST_PASSWORD") != null
            ? System.getenv("REQRES_TEST_PASSWORD")
            : "cityslicka";

    /**
     * Пароль для сценариев регистрации (опционально).
     * <p>
     * Раскомментируйте, если в тестах нужно явно разделять пароли для логина и регистрации.
     * Это полезно, когда API требует, чтобы пароль при регистрации отличался от пароля при логине,
     * либо когда нужно демонстрировать разные тестовые сценарии на собеседовании.
     *
     * Пример использования:
     * {@code var payload = new RegisterRequest(EMAIL, REGISTER_PASSWORD);}
     */
    // public static final String REGISTER_PASSWORD = System.getenv("REQRES_TEST_REGISTER_PASS") != null
    //         ? System.getenv("REQRES_TEST_REGISTER_PASS")
    //         : "pistol";
}
