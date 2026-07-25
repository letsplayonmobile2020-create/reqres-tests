package com.example.qatests.tests;

import com.example.qatests.config.ConfigLoader;
import com.example.qatests.steps.ReqresSteps;
import com.example.qatests.utils.LoggingConfigurator;
import io.qameta.allure.Step;
import io.restassured.RestAssured;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

public abstract class BaseReqresTest {

    protected ReqresSteps steps;

    // Читаем из ENV, а не из -D флага. Это работает и локально, и в CI (GitHub Actions)
    private static final boolean IS_AUTH_TESTS_ENABLED =
            Boolean.parseBoolean(System.getenv("RUN_AUTH_TESTS") != null
                    ? System.getenv("RUN_AUTH_TESTS")
                    : "false");

    /**
     * Проверка условия запуска теста с авторизацией.
     * Если флаг выключен — тест будет SKIPPED (не FAILED).
     */
    protected void skipIfAuthTestsDisabled() {
        Assumptions.assumeTrue(
                IS_AUTH_TESTS_ENABLED,
                "Тест требует валидный API-ключ. Установите переменную окружения RUN_AUTH_TESTS=true"
        );
    }

    @BeforeAll
    static void globalSetup() {
        // Убрали throws Exception — JUnit 5 этого не любит
        try {
            LoggingConfigurator.configureGlobalLogging(com.example.qatests.config.LogLevel.ALL);
        } catch (Exception e) {
            // Если логирование не получилось — хотя бы залогируем ошибку в консоль
            System.err.println("Не удалось настроить глобальное логирование: " + e.getMessage());
        }
    }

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

    protected String getApiKey() {
        return ConfigLoader.getApiKey("REQRES_API_KEY");
    }
}