package io.github.v1adv1.qacore.ui.annotation;

import java.lang.annotation.*;

/** Описывает UI-компонент для отчётности */
@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ComponentInfo {
    /** Название компонента */
    String title();
}
