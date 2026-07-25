package com.example.qatests.utils;

import io.restassured.response.Response;
import java.util.function.Supplier;

/**
 * Утилита для выполнения запросов с повторными попытками.
 * Решает проблему нестабильности API (flaky tests).
 */
public class RetryHelper {

    // Объявляем константы прямо здесь, чтобы код точно компилировался
    private static final int MAX_RETRIES = 3;
    private static final long DELAY_MS = 1000; // 1 секунда задержки

    /**
     * Выполняет запрос с автоматическим повтором при ошибке сети или 5xx.
     *
     * @param supplier Лямбда-выражение, которое выполняет HTTP-запрос (возвращает Response).
     * @return Ответ сервера, если запрос успешен.
     * @throws RuntimeException Если все попытки исчерпаны.
     */
    public static Response executeWithRetry(Supplier<Response> supplier) {
        Exception lastException = null; // Ловим Exception, а не RuntimeException, чтобы поймать сетевые ошибки RestAssured

        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                System.out.println("[RetryHelper] Попытка #" + attempt + " из " + MAX_RETRIES);

                Response response = supplier.get();
                int statusCode = response.statusCode();

                // ВАЖНО: Мы считаем успехом любой валидный HTTP-ответ.
                // 2xx - это успех.
                // 401 - это тоже успех для теста (мы получили ожидаемую ошибку авторизации).
                if (statusCode >= 200 && statusCode < 300 || statusCode == 401) {
                    System.out.println("[RetryHelper] Запрос выполнен успешно (статус " + statusCode + ") на попытке #" + attempt);
                    return response;
                }

                // Если тут - значит сервер вернул 5xx (ошибка сервера) или что-то странное.
                System.out.println("[RetryHelper] Получен нестабильный статус " + statusCode + ". Пробуем снова...");

            } catch (Exception e) {
                // ИСПРАВЛЕНИЕ: Ловим Exception, чтобы перехватить и сетевые таймауты, и другие ошибки RestAssured
                lastException = e;
                System.out.println("[RetryHelper] Исключение на попытке #" + attempt + ": " + e.getMessage());
            }

            // Если это не последняя попытка, ждем перед следующей
            if (attempt < MAX_RETRIES) {
                try {
                    Thread.sleep(DELAY_MS);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Поток прерван во время ожидания retry", ie);
                }
            }
        }

        // Если цикл закончился, значит все попытки провалились
        throw new RuntimeException(
                "Все попытки исчерпаны (" + MAX_RETRIES + "). Запрос не выполнен.",
                lastException
        );
    }
}