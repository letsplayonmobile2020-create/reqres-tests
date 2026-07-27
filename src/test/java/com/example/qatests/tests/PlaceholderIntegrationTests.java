package com.example.qatests.tests;

import com.example.qatests.config.Config;
import com.example.qatests.utils.DatabaseHelper;
import io.qameta.allure.Allure;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Набор интеграционных тестов для API JSONPlaceholder с кросс‑проверкой через БД и контрактные проверки.
 * <p>
 * Класс демонстрирует ключевые практики:
 * <ul>
 *     <li>связка REST‑тестов с проверкой данных в БД (SQL JOIN/агрегации);</li>
 *     <li>контрактная валидация по JSON‑схеме;</li>
 *     <li>структурирование отчётов через Allure‑шаги для наглядности на собеседовании и в CI/CD;</li>
 *     <li>использование абстракций (шаги, конфиг) для переиспользуемости и читаемости.</li>
 * </ul>
 * <p>
 * Наследуется от {@link BasePlaceholderTest}, получая готовую инфраструктуру:
 * логирование, настройку baseURI, управление состоянием БД.
 *
 * @author Команда проекта reqres-tests
 * @version 1.0
 * @since 1.0
 */
public class PlaceholderIntegrationTests extends BasePlaceholderTest {

    /**
     * Smoke‑тест API: проверка базового сценария получения пользователя.
     * <p>
     * Сценарий включает:
     * <ol>
     *     <li>отправку GET‑запроса для получения пользователя с ID {@link Config#EXPECTED_USER_ID};</li>
     *     <li>проверку HTTP‑статуса 200;</li>
     *     <li>валидацию ожидаемого имени пользователя в теле ответа.</li>
     * </ol>
     * <p>
     * Все действия оформлены как отдельные шаги Allure для прозрачного отчёта:
     * такой подход часто спрашивают на собеседованиях как пример «понятных автотестов».
     */
    @Test
    void getUser_shouldReturnStatusCode200() {
        Response response = Allure.step("Отправляем GET‑запрос для получения пользователя по ID", () -> {
            return steps.getUserById(Config.EXPECTED_USER_ID);
        });

        Allure.step("Проверяем, что статус ответа равен 200", () -> {
            steps.assertStatusCode(response, 200);
        });

        Allure.step("Проверяем, что в ответе имя пользователя соответствует ожидаемому", () -> {
            steps.assertUserName(response, Config.EXPECTED_USER_NAME);
        });
    }

    /**
     * Интеграционный тест: проверка бизнес‑логики через агрегацию данных в БД.
     * <p>
     * Проверяет, что у пользователя с ID {@link Config#EXPECTED_USER_ID} в тестовой БД
     * хранится ровно 2 поста, используя SQL‑агрегацию (COUNT) и JOIN.
     * <p>
     * Этот тест закрывает пункт плана «SQL для собеседований»:
     * интервьюеры часто просят показать не просто SELECT, а осмысленную проверку данных,
     * которая отражает реальную бизнес‑логику.
     *
     * @throws Exception если не удалось выполнить SQL‑запрос или проверить результат
     */
    @Test
    void verifyPostsCountViaJoinAndAggregation() throws Exception {
        Allure.step("Выполняем SQL‑запрос для получения количества постов пользователя", () -> {
            int postsCount = DatabaseHelper.getPostsCountForUser(Config.EXPECTED_USER_ID);
            assertEquals(2, postsCount, "У пользователя " + Config.EXPECTED_USER_ID + " должно быть ровно 2 поста");
        });
    }

    /**
     * Контрактный тест: валидация структуры ответа API по JSON‑схеме.
     * <p>
     * Проверяет, что ответ API для пользователя соответствует заранее описанной схеме
     * {@code schemas/user_response.json}. Это закрывает пункт плана по контрактному тестированию
     * и демонстрирует умение работать с формальными спецификациями.
     * <p>
     * Такой тест защищает от неожиданных изменений структуры API и повышает надёжность
     * автотестов в CI/CD: если разработчик изменит поля в ответе, тест сразу упадёт.
     */
    @Test
    void verifyJsonSchemaForUser() {
        Response response = Allure.step("Отправляем GET‑запрос для получения пользователя по ID", () -> {
            return steps.getUserById(Config.EXPECTED_USER_ID);
        });

        Allure.step("Проверяем, что ответ соответствует JSON‑схеме", () -> {
            steps.assertJsonSchema(response, "schemas/user_response.json");
        });
    }
}