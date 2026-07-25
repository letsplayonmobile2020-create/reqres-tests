package com.example.qatests.utils;

public class TestData {
    // Сначала смотрим в переменную окружения, если нет — берем дефолт
    public static final String EMAIL = System.getenv("REQRES_TEST_EMAIL") != null
            ? System.getenv("REQRES_TEST_EMAIL")
            : "eve.holt@reqres.in";

    public static final String PASSWORD = System.getenv("REQRES_TEST_PASSWORD") != null
            ? System.getenv("REQRES_TEST_PASSWORD")
            : "cityslicka";

    // Если хочешь вынести и пароль для регистрации тоже, раскомментируй ниже:
    // public static final String REGISTER_PASSWORD = System.getenv("REQRES_TEST_REGISTER_PASS") != null
    //         ? System.getenv("REQRES_TEST_REGISTER_PASS")
    //         : "pistol";
}
