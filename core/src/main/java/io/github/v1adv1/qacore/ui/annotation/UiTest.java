package io.github.v1adv1.qacore.ui.annotation;

import com.microsoft.playwright.junit.UsePlaywright;
import io.github.v1adv1.qacore.ui.config.PlaywrightOptions;
import io.github.v1adv1.qacore.ui.extension.UiArtifactsExtension;
import io.github.v1adv1.qacore.ui.extension.UiTimeoutExtension;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.annotation.*;

/**
 * Подключает инфраструктуру base.Core Framework для UI-тестов:
 * жизненный цикл Playwright, конфигурацию и таймауты.
 */
@Target(ElementType.TYPE) // Разрешает применение к классам и интерфейсам
@Retention(RetentionPolicy.RUNTIME) // Позволяет получать аннотацию через Reflection во время выполнения
@Inherited // Позволяет наследовать аннотацию дочерним классам
@Tag("io/github/v1adv1/qacore/ui")
@UsePlaywright(PlaywrightOptions.class)
@ExtendWith({
        UiTimeoutExtension.class,
        UiArtifactsExtension.class
})
public @interface UiTest {}