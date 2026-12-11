package ui;

import ui.annotation.UiTest;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.Test;
import ui.reporting.UiAttachments;

@UiTest
class UiAttachmentsTest {

    @Test
    void shouldAttachScreenshot(Page page) {
        page.setContent("<h1>Hello Allure</h1>");

        UiAttachments.screenshot(page);
    }
}
