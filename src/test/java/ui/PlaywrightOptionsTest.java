package ui;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.junit.UsePlaywright;
import ui.config.ConfigLoader;
import ui.config.PlaywrightOptions;
import ui.config.UiConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@UsePlaywright(PlaywrightOptions.class)
class PlaywrightOptionsTest {

    @Test
    void shouldApplyBrowserOptions(Browser browser, Page page) {
        UiConfig config = ConfigLoader.load(UiConfig.class);

        assertEquals(config.browser(), browser.browserType().name());
        assertEquals(config.viewportWidth(), page.viewportSize().width);
        assertEquals(config.viewportHeight(), page.viewportSize().height);
    }
}