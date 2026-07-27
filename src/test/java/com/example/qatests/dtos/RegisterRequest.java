package com.example.qatests.dtos;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.JsonAutoDetect.Visibility;

/**
 * DTO для запроса регистрации пользователя в API Reqres.
 * <p>
 * Класс реализует сразу несколько важных практик:
 * <ul>
 *     <li>использование record (Java 16+) — лаконичный, неизменяемый DTO без бойлерплейта (нет геттеров, сеттеров, toString и т.п.);</li>
 *     <li>настройка видимости полей для Jackson — аннотация {@link JsonAutoDetect} нужна, чтобы RestAssured корректно сериализовал record в JSON;</li>
 *     <li>чёткая контрактная модель данных — сразу видно, какие поля требуются для эндпоинта регистрации;</li>
 *     <li>неизменяемость — снижает риск ошибок при передаче данных между слоями теста.</li>
 * </ul>
 * <p>
 * Используется в классах шагов (например, {@link com.example.qatests.steps.ReqresSteps})
 * для формирования тела POST‑запроса на регистрацию.
 *
 * @author Команда проекта reqres-tests
 * @version 1.0
 * @since 1.0
 */
@JsonAutoDetect(fieldVisibility = Visibility.ANY)
public record RegisterRequest(String email, String password) {}
