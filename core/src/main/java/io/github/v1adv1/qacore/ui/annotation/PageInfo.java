package io.github.v1adv1.qacore.ui.annotation;

import java.lang.annotation.*;

/**
 * Описывает UI-страницу для отчётности и диагностики
 */
@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface PageInfo {
    /** Название страницы */
    String title();
}