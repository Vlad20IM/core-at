package io.github.v1adv1.qacore.ui.extension;

import com.microsoft.playwright.Page;
import io.github.v1adv1.qacore.config.ConfigLoader;
import io.github.v1adv1.qacore.ui.annotation.UiTest;
import io.github.v1adv1.qacore.ui.config.UiConfig;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@UiTest
class UiAssertionTimeoutTest {

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 5, 6})
    void shouldApplyAssertionTimeout(int invocation, Page page) {
        UiConfig config = ConfigLoader.load(UiConfig.class);

        page.setContent("<h1>Hello</h1>");

        long start = System.nanoTime();

        assertThrows(AssertionError.class, () ->
                assertThat(page.locator("#missing")).isVisible()
        );

        long elapsed = (System.nanoTime() - start) / 1_000_000;

        System.out.printf(
                "Thread: %s | Expected: %d ms | Actual: %d ms%n",
                Thread.currentThread().getName(),
                config.assertionTimeout(),
                elapsed
        );

        org.assertj.core.api.Assertions.assertThat(elapsed)
                .isBetween(
                        config.assertionTimeout() - 100L,
                        config.assertionTimeout() + 2000L
                );
    }
}