package ui.annotation;

import com.microsoft.playwright.junit.UsePlaywright;
import ui.config.PlaywrightOptions;
import ui.extension.UiArtifactsExtension;
import ui.extension.UiTimeoutExtension;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.annotation.*;

/**
 * Подключает инфраструктуру base.Core Framework для UI-тестов:
 * жизненный цикл Playwright, конфигурацию и таймауты.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Inherited
@Tag("ui")
@UsePlaywright(PlaywrightOptions.class)
@ExtendWith({
        UiTimeoutExtension.class,
        UiArtifactsExtension.class
})
public @interface UiTest {}