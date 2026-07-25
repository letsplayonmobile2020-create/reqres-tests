package com.example.qatests.config;

public class Config {
    // Основной URL для Reqres
    public static final String REQRES_BASE_URL = "https://reqres.in";

    // URL для JSONPlaceholder (для демонстрации разных API)
    public static final String JSON_PLACEHOLDER_BASE_URL = "https://jsonplaceholder.typicode.com";

    // Имя переменной окружения, где должен лежать API‑ключ
    public static final String API_KEY_ENV_NAME = "REQRES_API_KEY";

    // Значение по умолчанию (fallback) для локального запуска без ENV
    public static final String API_KEY_DEFAULT = "testkey";

    // Эндпоинты JSONPlaceholder (чтобы не хардкодить "/users/1" в тестах)
    public static final String JSON_PLACEHOLDER_USERS_PATH = "/users";

    // Ожидаемые тестовые данные (для читаемости тестов)
    public static final int EXPECTED_USER_ID = 1;
    public static final String EXPECTED_USER_NAME = "Leanne Graham";
}

