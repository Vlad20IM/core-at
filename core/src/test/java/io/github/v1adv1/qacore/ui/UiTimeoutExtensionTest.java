package io.github.v1adv1.qacore.ui;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;
import io.github.v1adv1.qacore.config.ConfigLoader;
import io.github.v1adv1.qacore.ui.annotation.UiTest;
import io.github.v1adv1.qacore.ui.config.UiConfig;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Проверяет применение таймаутов UI-тестов.
 */
@UiTest
class UiTimeoutExtensionTest {

    @Test
    void shouldApplyDefaultTimeout(Page page) {
        UiConfig config = ConfigLoader.load(UiConfig.class);

        page.setContent("<h1>Hello</h1>");

        long start = System.nanoTime();

        assertThrows(TimeoutError.class, () ->
                page.locator("#missing").click()
        );

        long elapsed = (System.nanoTime() - start) / 1_000_000;

        assertThat(elapsed)
                .as("Время ожидания действия")
                .isBetween(
                        config.timeout() - 100L,
                        config.timeout() + 2000L
                );
    }
}