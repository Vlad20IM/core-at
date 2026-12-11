package ui;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.junit.UsePlaywright;
import ui.config.PlaywrightOptions;
import ui.extension.UiTimeoutExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeout;

@UsePlaywright(PlaywrightOptions.class)
@ExtendWith(UiTimeoutExtension.class)
class UiTimeoutExtensionTest {

    @Test
    void shouldApplyDefaultTimeout(Page page) {
        page.setContent("<h1>Hello</h1>");

        assertTimeout(Duration.ofSeconds(5), () ->
                assertThrows(TimeoutError.class, () ->
                        page.locator("#missing").click()
                )
        );
    }
}