package com.example.qatests.tests;

import com.example.qatests.config.ConfigLoader;
import com.example.qatests.steps.ReqresSteps;
import com.example.qatests.utils.LoggingConfigurator;
import io.restassured.RestAssured;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

/**
 * Базовый класс для интеграционных тестов API Reqres с поддержкой авторизации.
 * <p>
 * Класс реализует ключевые практики:
 * <ul>
 *     <li>управление запуском тестов по флагу из переменной окружения (удобно для выборочного прогона в CI);</li>
 *     <li>валидация наличия API‑ключа перед каждым тестом (защита от «тихих» падений и лишних запросов);</li>
 *     <li>единая настройка RestAssured и инициализация шагов перед каждым тестом;</li>
 *     <li>глобальная настройка логирования для прозрачности отладки (локально и в пайплайне);</li>
 *     <li>корректная обработка отсутствующих зависимостей через {@link Assumptions} вместо ошибок (тест пропускается, а не падает).</li>
 * </ul>
 * <p>
 * Наследуется всеми тестами Reqres (например, {@link ReqresSmokeTests}), гарантируя
 * единообразное поведение и предсказуемое состояние перед каждым сценарием.
 *
 * @author Команда проекта reqres-tests
 * @version 1.0
 * @since 1.0
 */
public abstract class BaseReqresTest {

    /**
     * Защищённое поле, предоставляющее доступ к экземпляру шагов {@link ReqresSteps}.
     * <p>
     * Инициализируется в методе {@link #setUp()}, содержит логику выполнения запросов
     * и проверок для API Reqres. Используется в дочерних тестовых классах.
     */
    protected ReqresSteps steps;

    /**
     * Флаг, определяющий, разрешён ли запуск тестов, требующих авторизации.
     * <p>
     * Значение берётся из переменной окружения {@code RUN_AUTH_TESTS}:
     * <ul>
     *     <li>если переменная установлена и равна {@code true} — тесты выполняются;</li>
     *     <li>в остальных случаях тесты будут пропущены через {@link #skipIfAuthTestsDisabled()}.</li>
     * </ul>
     * <p>
     * Такой подход позволяет гибко управлять прогонкой в CI/CD (GitHub Actions):
     * например, запускать только smoke без чувствительных данных, а авторизацию — отдельно.
     */
    private static final boolean IS_AUTH_TESTS_ENABLED =
            Boolean.parseBoolean(System.getenv("RUN_AUTH_TESTS") != null
                    ? System.getenv("RUN_AUTH_TESTS")
                    : "false");

    /**
     * Проверяет условие запуска теста, требующего авторизации.
     * <p>
     * Если флаг {@link #IS_AUTH_TESTS_ENABLED} выключен, тест будет корректно пропущен
     * через {@link Assumptions#assumeTrue(boolean, String)} вместо падения с ошибкой.
     * Это важно для CI: отчёт показывает SKIP, а не FAIL, что не блокирует пайплайн.
     * <p>
     * Сообщение об ошибке содержит инструкцию по включению тестов через переменную окружения.
     */
    protected void skipIfAuthTestsDisabled() {
        Assumptions.assumeTrue(
                IS_AUTH_TESTS_ENABLED,
                "Тест требует валидный API-ключ. Установите переменную окружения RUN_AUTH_TESTS=true"
        );
    }

    /**
     * Глобальная настройка окружения перед запуском всех тестов в классе.
     * <p>
     * Выполняется один раз перед первым тестом:
     * <ol>
     *     <li>настраивает глобальное логирование с максимальным уровнем детализации
     *         через {@link LoggingConfigurator#configureGlobalLogging(com.example.qatests.config.LogLevel)}.</li>
     * </ol>
     * <p>
     * Ошибки конфигурации логирования не прерывают запуск тестов, а выводятся в stderr,
     * чтобы не блокировать CI при временных проблемах с настройкой логгера.
     */
    @BeforeAll
    static void globalSetup() {
        try {
            LoggingConfigurator.configureGlobalLogging(com.example.qatests.config.LogLevel.ALL);
        } catch (Exception e) {
            System.err.println("Не удалось настроить глобальное логирование: " + e.getMessage());
        }
    }

    /**
     * Подготовка окружения перед каждым отдельным тестовым методом.
     * <p>
     * Выполняет следующие действия:
     * <ol>
     *     <li>устанавливает базовый URI для всех запросов RestAssured через
     *         {@link ConfigLoader#getReqresBaseUri()} (поддержка переопределения через ENV);</li>
     *     <li>получает API‑ключ через {@link #getApiKey()};</li>
     *     <li>проверяет, что ключ не пустой — иначе выбрасывает {@link IllegalStateException}
     *         с понятной инструкцией по настройке переменной окружения;</li>
     *     <li>создаёт новый экземпляр {@link ReqresSteps}, передавая API‑ключ для авторизации.</li>
     * </ol>
     * <p>
     * Такая настройка гарантирует, что каждый тест стартует с чистым состоянием клиента
     * RestAssured и валидными учётными данными, что критично для стабильности автотестов
     * в CI/CD и при параллельном запуске.
     */
    @BeforeEach
    void setUp() {
        RestAssured.baseURI = ConfigLoader.getReqresBaseUri();

        String key = getApiKey();
        if (key == null || key.isBlank()) {
            throw new IllegalStateException(
                    "REQRES_API_KEY не задан. Установите переменную окружения REQRES_API_KEY. " +
                            "Это нужно и для локальных тестов, и для CI."
            );
        }

        steps = new ReqresSteps(key);
    }

    /**
     * Вспомогательный метод для получения API‑ключа.
     * <p>
     * Делегирует логику получения ключа классу {@link ConfigLoader}, запрашивая ключ
     * по имени переменной окружения {@code REQRES_API_KEY}.
     * Приоритет: переменная окружения > значение из properties.
     *
     * @return API‑ключ в виде строки (может быть пустой, если ключ не найден)
     */
    protected String getApiKey() {
        return ConfigLoader.getApiKey("REQRES_API_KEY");
    }
}