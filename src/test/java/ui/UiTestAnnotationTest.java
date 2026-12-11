package ui;

import ui.annotation.UiTest;
import com.microsoft.playwright.Page;
import ui.config.ConfigLoader;
import ui.config.UiConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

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