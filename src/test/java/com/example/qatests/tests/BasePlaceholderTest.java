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
 * <p>
 * Обеспечивает общую инфраструктуру для всех тестов, работающих с API JSONPlaceholder:
 * <ul>
 *     <li>настройка глобального уровня логирования перед запуском тестов;</li>
 *     <li>однократная инициализация тестовой базы данных для всего класса тестов;</li>
 *     <li>установка базового URI для RestAssured перед каждым отдельным тестом;</li>
 *     <li>создание экземпляра шагов {@link PlaceholderSteps} с корректными параметрами;</li>
 *     <li>очистка тестовой базы данных после каждого теста.</li>
 * </ul>
 * <p>
 * Класс объявлен как {@code abstract}, поскольку предназначен только для наследования
 * и не должен использоваться для прямого создания экземпляров.
 *
 * @author Команда проекта reqres-tests
 * @version 1.0
 * @since 1.0
 */
public abstract class BasePlaceholderTest {

    /**
     * Защищённое поле, предоставляющее доступ к экземпляру шагов {@link PlaceholderSteps}.
     * <p>
     * Используется в дочерних тестовых классах для выполнения типовых действий
     * над API JSONPlaceholder (получение пользователей, проверка статусов и т.д.).
     * Инициализируется в методе {@link #setUp()}.
     */
    protected PlaceholderSteps steps;

    /**
     * Глобальная настройка окружения перед запуском всех тестов в классе.
     * <p>
     * Выполняется один раз перед первым тестом в классе:
     * <ol>
     *     <li>Настраивает глобальное логирование с максимальным уровнем детализации
     *         через {@link LoggingConfigurator#configureGlobalLogging(LogLevel)}.</li>
     *     <li>Инициализирует тестовую базу данных через {@link DatabaseHelper#init()}.</li>
     * </ol>
     * <p>
     * Метод помечен как {@code static}, поскольку {@code @BeforeAll} требует статического контекста.
     *
     * @throws Exception если не удалось настроить логирование или инициализировать БД
     */
    @BeforeAll
    static void globalSetup() throws Exception {
        LoggingConfigurator.configureGlobalLogging(LogLevel.ALL);
        DatabaseHelper.init();
    }

    /**
     * Подготовка окружения перед каждым отдельным тестовым методом.
     * <p>
     * Выполняется перед каждым тестом:
     * <ol>
     *     <li>Устанавливает базовый URI для всех запросов RestAssured, используя значение
     *         из конфигурации через {@link ConfigLoader#getPlaceholderBaseUri()}.</li>
     *     <li>Создаёт новый экземпляр {@link PlaceholderSteps}, передавая:
     *         <ul>
     *             <li>базовый URI API JSONPlaceholder;</li>
     *             <li>путь к ресурсу пользователей ({@code /users}), полученный через
     *                 {@link ConfigLoader#getPlaceholderUsersPath()}.</li>
     *         </ul>
     *     </li>
     * </ol>
     * <p>
     * Такая настройка гарантирует, что каждый тест стартует с чистым и предсказуемым состоянием
     * клиента RestAssured и актуальным экземпляром шагов.
     */
    @BeforeEach
    void setUp() {
        RestAssured.baseURI = ConfigLoader.getPlaceholderBaseUri();
        steps = new PlaceholderSteps(
                ConfigLoader.getPlaceholderBaseUri(),
                ConfigLoader.getPlaceholderUsersPath()
        );
    }

    /**
     * Очистка окружения после каждого тестового метода.
     * <p>
     * Выполняется после каждого теста для обеспечения изоляции между ними.
     * Очищает тестовую базу данных, удаляя созданные в ходе теста данные,
     * через вызов {@link DatabaseHelper#cleanup()}.
     * <p>
     * Это соответствует принципу атомарности тестов: каждый тест должен
     * начинаться с чистого состояния и не зависеть от результатов предыдущих.
     *
     * @throws Exception если не удалось выполнить очистку БД
     */
    @AfterEach
    void tearDown() throws Exception {
        DatabaseHelper.cleanup();
    }
}