package com.example.qatests.utils;

import java.sql.*;

/**
 * Утилита для подготовки и работы с тестовой базой данных.
 *
 * Почему это важно для портфолио:
 * - Использует in-memory H2 (быстро, не требует установки сервера БД).
 * - Реализует правильную работу с ресурсами через try-with-resources.
 * - Содержит бизнес-логику в SQL (JOIN + агрегация), что любят спрашивать на собеседованиях.
 */
public class DatabaseHelper {

    // URL для in-memory базы H2.
    // DB_CLOSE_DELAY=-1 означает, что база не закроется, пока работает JVM.
    // Это критично для тестов: иначе после первого запроса к БД она исчезнет.
    private static final String JDBC_URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";

    /**
     * Инициализирует тестовую БД: создаёт таблицы и наполняет их данными.
     * Вызывается один раз перед запуском всех интеграционных тестов (@BeforeAll).
     */
    public static void init() throws SQLException {
        try (Connection conn = DriverManager.getConnection(JDBC_URL)) {
            createUsersTable(conn);
            createPostsTable(conn);
        }
    }

    private static void createUsersTable(Connection conn) throws SQLException {
        String sql = """
            CREATE TABLE IF NOT EXISTS users (
                id INT PRIMARY KEY,
                name VARCHAR(50) NOT NULL
            )
            """;
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            // Вставляем данные только если таблица пуста (защита от дублирования при повторных запусках)
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    stmt.execute("INSERT INTO users VALUES (1, 'Alice'), (2, 'Bob')");
                }
            }
        }
    }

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
            // Аналогично: вставляем данные, только если таблица пуста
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
     * Возвращает количество постов для конкретного пользователя.
     * Демонстрирует умение писать JOIN и использовать агрегатные функции в SQL.
     *
     * @param userId ID пользователя
     * @return Количество постов
     * @throws SQLException Если произошла ошибка БД
     */
    public static int getPostsCountForUser(int userId) throws SQLException {
        // Используем параметризированный запрос для защиты от SQL-инъекций (даже в тестах это хороший тон)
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
     * Полная очистка тестовой БД.
     * Удаляет все данные из таблиц.
     * Вызывается в @AfterEach, чтобы гарантировать изолированность каждого теста.
     */
    public static void cleanup() throws SQLException {
        try (Connection conn = DriverManager.getConnection(JDBC_URL)) {
            try (Statement stmt = conn.createStatement()) {
                // Порядок важен: сначала удаляем зависимые таблицы (posts), потом основные (users)
                stmt.executeUpdate("DELETE FROM posts");
                stmt.executeUpdate("DELETE FROM users");
            }
        }
    }

    /**
     * Полное пересоздание БД (опционально, если нужно сбросить структуру).
     * Обычно достаточно cleanup(), но иногда полезно иметь и этот метод.
     */
    public static void reset() throws SQLException {
        try (Connection conn = DriverManager.getConnection(JDBC_URL)) {
            try (Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("DROP TABLE IF EXISTS posts");
                stmt.executeUpdate("DROP TABLE IF EXISTS users");
            }
            // После дропа таблиц можно снова вызвать init(), если нужно
            // init();
        }
    }
}
