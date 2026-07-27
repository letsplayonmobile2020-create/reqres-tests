package com.example.qatests.tests;

import com.example.qatests.dtos.RegisterRequest;
import com.example.qatests.utils.RetryHelper;
import com.example.qatests.utils.TestData;
import io.qameta.allure.Allure;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

/**
 * Набор smoke- и regression-тестов для API Reqres.
 * <p>
 * Класс покрывает ключевые сценарии для твоего плана Full Stack QA:
 * <ul>
 *     <li>позитивные и негативные проверки авторизации и регистрации (регрессия);</li>
 *     <li>валидация пагинации (структура ответа, размеры данных);</li>
 *     <li>использование DTO для формирования запросов (подготовка к собеседованиям);</li>
 *     <li>обработка нестабильности API через Retry (важно для CI/CD);</li>
 *     <li>детализация отчёта через атомарные Allure-шаги (прозрачность для команды и интервьюера).</li>
 * </ul>
 * <p>
 * Наследуется от {@link BaseReqresTest}, получая готовую инфраструктуру:
 * настройку baseURI, управление авторизацией, вспомогательные методы для проверок.
 *
 * @author Команда проекта reqres-tests
 * @version 1.0
 * @since 1.0
 */
public class ReqresSmokeTests extends BaseReqresTest {

    /**
     * Smoke-тест: проверка пагинации пользователей (страница 2) с авторизацией.
     * <p>
     * Сценарий валидирует структуру пагинационного ответа:
     * <ol>
     *     <li>HTTP-статус 200;</li>
     *     <li>номер страницы равен 2;</li>
     *     <li>размер страницы (per_page) равен 6;</li>
     *     <li>в массиве {@code data} ровно 6 записей.</li>
     * </ol>
     * <p>
     * Тест пропускает выполнение, если тесты авторизации отключены
     * (через {@link #skipIfAuthTestsDisabled()}), что удобно для выборочного прогона в CI.
     */
    @Test
    void smoke_usersPagination_withAuth_shouldReturn200() {
        skipIfAuthTestsDisabled();

        Response response = Allure.step("Отправляем запрос пагинации пользователей (page=2) с авторизацией", () -> {
            return steps.requestUsersPage(2);
        });

        Allure.step("Проверяем, что статус ответа равен 200", () -> {
            steps.assertStatusCode(response, 200);
        });

        Allure.step("Проверяем, что номер страницы равен 2", () -> {
            steps.assertPageNumber(response, 2);
        });

        Allure.step("Проверяем, что per_page равен 6", () -> {
            steps.assertPerPage(response, 6);
        });

        Allure.step("Проверяем, что в data ровно 6 записей", () -> {
            steps.assertDataSize(response, 6);
        });
    }

    /**
     * Smoke-тест: пагинация пользователей с механизмом повторных попыток (Retry).
     * <p>
     * Демонстрирует устойчивость тестов к временным сбоям API за счёт
     * оборачивания запроса в {@link RetryHelper#executeWithRetry(java.util.function.Supplier)}.
     * <p>
     * Проверяет:
     * <ul>
     *     <li>успешный ответ со статусом 200 после одной или нескольких попыток;</li>
     *     <li>корректность номера страницы (2).</li>
     * </ul>
     * <p>
     * Такой подход закрывает пункт плана по обработке нестабильных API
     * и делает тесты пригодными для CI/CD, где сетевые ошибки случаются чаще.
     */
    @Test
    void smoke_usersPagination_shouldReturn200() {
        skipIfAuthTestsDisabled();

        Response response = Allure.step("Выполняем запрос с повторной попыткой (Retry) для страницы 2", () -> {
            return RetryHelper.executeWithRetry(() -> steps.requestUsersPage(2));
        });

        Allure.step("Проверяем, что статус ответа равен 200", () -> {
            steps.assertStatusCode(response, 200);
        });

        Allure.step("Проверяем, что номер страницы равен 2", () -> {
            steps.assertPageNumber(response, 2);
        });
    }

    /**
     * Regression-тест: позитивная регистрация пользователя с использованием DTO.
     * <p>
     * Использует класс {@link RegisterRequest} для инкапсуляции данных запроса,
     * что соответствует хорошей практике структурирования автотестов и часто
     * проверяется на собеседованиях.
     * <p>
     * Ожидаемые результаты:
     * <ul>
     *     <li>статус 200;</li>
     *     <li>наличие поля {@code id} в ответе.</li>
     * </ul>
     */
    @Test
    void regression_registerUser_positive() {
        skipIfAuthTestsDisabled();

        var payload = new RegisterRequest(TestData.EMAIL, "pistol");

        Response response = Allure.step("Отправляем запрос на регистрацию пользователя", () -> {
            return steps.registerUser(payload.email(), payload.password());
        });

        Allure.step("Проверяем, что статус ответа равен 200", () -> {
            steps.assertStatusCode(response, 200);
        });

        Allure.step("Проверяем, что в ответе присутствует id пользователя", () -> {
            steps.assertIdPresent(response);
        });
    }

    /**
     * Regression-тест: позитивный логин пользователя.
     * <p>
     * Проверяет успешный сценарий авторизации:
     * <ul>
     *     <li>статус 200;</li>
     *     <li>наличие токена в ответе.</li>
     * </ul>
     * <p>
     * Данные для входа берутся из {@link TestData}, что позволяет легко
     * менять тестовые значения через конфиг или переменные окружения.
     */
    @Test
    void regression_loginUser_positive() {
        skipIfAuthTestsDisabled();

        Response response = Allure.step("Отправляем запрос на логин пользователя", () -> {
            return steps.loginUser(TestData.EMAIL, TestData.PASSWORD);
        });

        Allure.step("Проверяем, что статус ответа равен 200", () -> {
            steps.assertStatusCode(response, 200);
        });

        Allure.step("Проверяем, что в ответе присутствует токен", () -> {
            steps.assertTokenPresent(response);
        });
    }

    /**
     * Regression-тест: негативная регистрация без API-ключа.
     * <p>
     * Проверяет обработку ошибки авторизации при отсутствии API-ключа:
     * <ul>
     *     <li>статус 401;</li>
     *     <li>сообщение об ошибке {@code missing_api_key}.</li>
     * </ul>
     * <p>
     * Такие негативные тесты закрывают требования к проверке граничных условий
     * и часто запрашиваются на собеседованиях как часть базового набора сценариев.
     */
    @Test
    void regression_registerUser_withoutAuth_shouldReturn401() {
        Response response = Allure.step("Отправляем запрос на регистрацию без API-ключа", () -> {
            return steps.registerUserWithoutAuth(TestData.EMAIL, "pistol");
        });

        Allure.step("Проверяем, что статус ответа равен 401", () -> {
            steps.assertStatusCode(response, 401);
        });

        Allure.step("Проверяем, что в ответе ошибка 'missing_api_key'", () -> {
            steps.assertMissingApiKeyError(response);
        });
    }

    /**
     * Regression-тест: негативный логин без API-ключа.
     * <p>
     * Аналогичен предыдущему тесту, но для сценария логина:
     * <ul>
     *     <li>статус 401;</li>
     *     <li>ошибка {@code missing_api_key}.</li>
     * </ul>
     * <p>
     * Позволяет убедиться, что защита от неавторизованных запросов
     * работает одинаково для разных эндпоинтов API.
     */
    @Test
    void regression_loginUser_withoutAuth_shouldReturn401() {
        Response response = Allure.step("Отправляем запрос на логин без API-ключа", () -> {
            return steps.loginUserWithoutAuth(TestData.EMAIL, TestData.PASSWORD);
        });

        Allure.step("Проверяем, что статус ответа равен 401", () -> {
            steps.assertStatusCode(response, 401);
        });

        Allure.step("Проверяем, что в ответе ошибка 'missing_api_key'", () -> {
            steps.assertMissingApiKeyError(response);
        });
    }
}