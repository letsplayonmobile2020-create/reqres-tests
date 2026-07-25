package com.example.qatests.config;

public enum LogLevel {
    OFF,      // вообще ничего не логировать (CI full run)
    STATUS,
    DEBUG_ALL, // <-- Новый режим: логируем ВСЁ, даже если тест зелёный
    ALL       // всё: заголовки, куки, тело запроса/ответа (локально / при падении)
}
