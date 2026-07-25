package com.example.qatests.tests;

import com.example.qatests.utils.DatabaseHelper;
import com.example.qatests.config.ConfigLoader;
import com.example.qatests.config.LogLevel;
import com.example.qatests.utils.LoggingConfigurator;
import io.restassured.RestAssured;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

public abstract class BasePlaceholderTest {

    @BeforeAll
    static void globalSetup() throws Exception {
        LoggingConfigurator.configureGlobalLogging(LogLevel.ALL);
        DatabaseHelper.init();  // БД нужна для валидаций под Placeholder
    }

    @BeforeEach
    void setUp() {
        RestAssured.baseURI = ConfigLoader.getPlaceholderBaseUri();
    }

    @AfterEach
    void tearDown() throws Exception {
        DatabaseHelper.cleanup();  // Очистка после каждого теста
    }

    protected String getApiKey() {
        return ConfigLoader.getApiKey("REQRES_API_KEY");
    }
}
