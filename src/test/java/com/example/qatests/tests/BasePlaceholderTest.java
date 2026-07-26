package com.example.qatests.tests;

import com.example.qatests.steps.PlaceholderSteps;
import com.example.qatests.utils.DatabaseHelper;
import com.example.qatests.config.ConfigLoader;
import com.example.qatests.config.LogLevel;
import com.example.qatests.utils.LoggingConfigurator;
import io.restassured.RestAssured;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

/**
 * Базовый класс для интеграционных тестов JSONPlaceholder.
 *
 * Отвечает за:
 * - настройку глобального логирования
 * - инициализацию БД (один раз на весь класс)
 * - установку baseURI для RestAssured перед каждым тестом
 * - очистку БД после каждого теста
 */
public abstract class BasePlaceholderTest {

    protected PlaceholderSteps steps;

    @BeforeAll
    static void globalSetup() throws Exception {
        LoggingConfigurator.configureGlobalLogging(LogLevel.ALL);
        DatabaseHelper.init();
    }

    @BeforeEach
    void setUp() {
        RestAssured.baseURI = ConfigLoader.getPlaceholderBaseUri();
        steps = new PlaceholderSteps(
                ConfigLoader.getPlaceholderBaseUri(),
                ConfigLoader.getReqresBaseUri()
        );
    }

    @AfterEach
    void tearDown() throws Exception {
        DatabaseHelper.cleanup();
    }
}