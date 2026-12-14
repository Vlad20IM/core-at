package io.github.v1adv1.qacore.ui.annotation;

import java.lang.annotation.*;

/** Название UI страницы для Allure отчётов */
@Target(ElementType.TYPE) // Разрешает применение к классам и интерфейсам
@Retention(RetentionPolicy.RUNTIME) // Позволяет получать аннотацию через Reflection во время выполнения
public @interface PageInfo {
    String title();
}