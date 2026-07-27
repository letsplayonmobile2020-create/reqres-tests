package com.example.qatests.utils;

import java.sql.*;

/**
 * Утилита для подготовки и работы с тестовой базой данных на базе in-memory H2.
 * <p>
 * Класс реализует ключевые практики:
 * <ul>
 *     <li>использование in-memory СУБД H2 — не требует установки сервера, быстрый старт, идеален для CI/CD;</li>
 *     <li>корректное управление ресурсами через try-with-resources — защита от утечек соединений;</li>
 *     <li>бизнес-логика на SQL (JOIN + агрегация) — закрывает пункт плана «SQL для собеседований»;</li>
 *     <li>параметризированные запросы — демонстрация безопасного кода даже в тестах;</li>
 *     <li>изоляция тестов через очистку данных после каждого теста — гарантия атомарности сценариев.</li>
 * </ul>
 * <p>
 * Используется в интеграционных тестах (например, {@link com.example.qatests.tests.PlaceholderIntegrationTests})
 * для кросс-проверки данных API с состоянием БД.
 *
 * @author Команда проекта reqres-tests
 * @version 1.0
 * @since 1.0
 */
public class DatabaseHelper {

    /**
     * URL подключения к in-memory базе данных H2.
     * <p>
     * Параметр {@code DB_CLOSE_DELAY=-1} критически важен: он запрещает автоматическое закрытие
     * базы данных сразу после потери последнего соединения. Это гарантирует, что БД будет доступна
     * на протяжении всего времени работы JVM (всех тестов), а не исчезнет после первого запроса.
     */
    private static final String JDBC_URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";

    /**
     * Инициализирует тестовую БД: создаёт таблицы и наполняет их начальными данными.
     * <p>
     * Вызывается один раз перед запуском всех тестов в классе (через {@code @BeforeAll}).
     * Гарантирует наличие структуры и базовых данных для интеграционных проверок.
     *
     * @throws SQLException если произошла ошибка при создании таблиц или вставке данных
     */
    public static void init() throws SQLException {
        try (Connection conn = DriverManager.getConnection(JDBC_URL)) {
            createUsersTable(conn);
            createPostsTable(conn);
        }
    }

    /**
     * Создаёт таблицу {@code users} и наполняет её тестовыми данными при первом запуске.
     * <p>
     * Логика защиты от дублирования:
     * <ol>
     *     <li>создаёт таблицу, если она ещё не существует;</li>
     *     <li>проверяет количество записей — если таблица пуста, вставляет пользователей Alice и Bob.</li>
     * </ol>
     * Это предотвращает ошибки при повторных запусках тестов в одной JVM.
     *
     * @param conn активное соединение с БД
     * @throws SQLException если произошла ошибка выполнения SQL
     */
    private static void createUsersTable(Connection conn) throws SQLException {
        String sql = """
            CREATE TABLE IF NOT EXISTS users (
                id INT PRIMARY KEY,
                name VARCHAR(50) NOT NULL
            )
            """;
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);

            // Проверяем, пуста ли таблица, чтобы избежать дублирования строк
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    stmt.execute("INSERT INTO users VALUES (1, 'Alice'), (2, 'Bob')");
                }
            }
        }
    }

    /**
     * Создаёт таблицу {@code posts} и наполняет её тестовыми данными при первом запуске.
     * <p>
     * Аналогично {@link #createUsersTable(Connection)}:
     * <ul>
     *     <li>гарантирует наличие таблицы;</li>
     *     <li>вставляет данные только при отсутствии записей.</li>
     * </ul>
     * Данные подобраны так, чтобы отражать бизнес-сценарий: у Alice — 2 поста, у Bob — 1 пост.
     * Это позволяет писать осмысленные проверки агрегации (COUNT + JOIN) для собеседований.
     *
     * @param conn активное соединение с БД
     * @throws SQLException если произошла ошибка выполнения SQL
     */
    private static void createPostsTable(Connection conn) throws SQLException {
        String sql = """
            CREATE TABLE IF NOT EXISTS posts (
                id INT PRIMARY KEY,
                user_id INT NOT NULL,
                title VARCHAR(200) NOT NULL
            )
            """;
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);

            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM posts")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    stmt.execute("""
                        INSERT INTO posts VALUES 
                        (101, 1, 'Post by Alice'), 
                        (102, 1, 'Another post by Alice'), 
                        (103, 2, 'Post by Bob')
                        """);
                }
            }
        }
    }

    /**
     * Возвращает количество постов для конкретного пользователя с использованием JOIN и агрегации.
     * <p>
     * Демонстрирует умение писать осмысленный SQL, который часто спрашивают на собеседованиях:
     * <ul>
     *     <li>JOIN таблицы {@code posts} с таблицей {@code users} по полю {@code user_id};</li>
     *     <li>фильтрация по ID пользователя;</li>
     *     <li>агрегатная функция {@code COUNT(*)} для подсчёта записей.</li>
     * </ul>
     * <p>
     * Для защиты от SQL-инъекций (даже в тестах) используется {@link PreparedStatement}
     * с параметром {@code ?}.
     *
     * @param userId ID пользователя, для которого нужно посчитать посты
     * @return количество постов пользователя
     * @throws SQLException если произошла ошибка БД
     */
    public static int getPostsCountForUser(int userId) throws SQLException {
        String sql = """
            SELECT COUNT(*) AS total
            FROM posts p
            JOIN users u ON p.user_id = u.id
            WHERE u.id = ?
            """;

        try (Connection conn = DriverManager.getConnection(JDBC_URL);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
                return 0;
            }
        }
    }

    /**
     * Полная очистка тестовой БД: удаляет все данные из таблиц.
     * <p>
     * Вызывается после каждого теста (через {@code @AfterEach}) для обеспечения изоляции сценариев.
     * Порядок операций важен из-за внешних ключей (если они будут добавлены):
     * сначала очищается зависимая таблица {@code posts}, затем основная {@code users}.
     *
     * @throws SQLException если произошла ошибка удаления данных
     */
    public static void cleanup() throws SQLException {
        try (Connection conn = DriverManager.getConnection(JDBC_URL)) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("DELETE FROM posts");
                stmt.executeUpdate("DELETE FROM users");
            }
        }
    }

    /**
     * Полное пересоздание структуры БД: удаляет таблицы и позволяет заново инициализировать их.
     * <p>
     * Используется опционально, когда недостаточно простой очистки данных (например,
     * при изменении схемы таблиц). Обычно достаточно {@link #cleanup()}.
     * <p>
     * Порядок DROP важен: сначала удаляется зависимая таблица ({@code posts}), затем основная ({@code users}).
     * После вызова этого метода можно вызвать {@link #init()}, чтобы восстановить структуру и данные.
     *
     * @throws SQLException если произошла ошибка удаления таблиц
     */
    public static void reset() throws SQLException {
        try (Connection conn = DriverManager.getConnection(JDBC_URL)) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("DROP TABLE IF EXISTS posts");
                stmt.executeUpdate("DROP TABLE IF EXISTS users");
            }
            // Раскомментируй строку ниже, если нужно сразу восстановить структуру и данные:
            // init();
        }
    }
}