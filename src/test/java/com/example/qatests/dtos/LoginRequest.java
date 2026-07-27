package com.example.qatests.dtos;

/**
 * DTO для запроса авторизации (логина) пользователя в API Reqres.
 * <p>
 * Этот класс дополняет набор контрактных моделей данных проекта
 * <ul>
 *     <li>использование record (Java 16+) — минимум кода, максимальная читаемость, неизменяемость;</li>
 *     <li>чёткое описание контракта запроса — сразу видно, какие поля требуются для логина;</li>
 *     <li>единообразие с другими DTO проекта (например, {@link RegisterRequest}) — упрощает поддержку;</li>
 *     <li>демонстрация понимания разделения слоёв: DTO как граница между тестом и API.</li>
 * </ul>
 * <p>
 * Примечание: для корректной сериализации в JSON RestAssured в Java 16+ record по умолчанию
 * работает без дополнительных аннотаций. Если позже понадобится тонкая настройка, можно добавить
 * {@link com.fasterxml.jackson.annotation.JsonAutoDetect} аналогично {@link RegisterRequest}.
 * <p>
 * Используется в классах шагов (например, {@link com.example.qatests.steps.ReqresSteps})
 * для формирования тела POST‑запроса на авторизацию.
 *
 * @author Команда проекта reqres-tests
 * @version 1.0
 * @since 1.0
 */
public record LoginRequest(String email, String password) {}
