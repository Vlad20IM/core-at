package io.github.v1adv1.qacore.ui;

import com.microsoft.playwright.Page;
import io.github.v1adv1.qacore.config.ConfigLoader;
import io.github.v1adv1.qacore.ui.annotation.UiTest;
import io.github.v1adv1.qacore.ui.config.UiConfig;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

@UiTest
class UiTestAnnotationTest {

    @Test
    void shouldProvideConfiguredPage(Page page) {
        UiConfig config = ConfigLoader.load(UiConfig.class);

        assertEquals(config.viewportWidth(), page.viewportSize().width);
        assertEquals(config.viewportHeight(), page.viewportSize().height);

        page.setContent("<h1>Hello base.Core</h1>");
        assertThat(page.locator("h1")).hasText("Hello base.Core");
    }
}