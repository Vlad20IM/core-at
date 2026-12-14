package io.github.v1adv1.qacore.ui;

import com.microsoft.playwright.Page;
import io.github.v1adv1.qacore.ui.annotation.UiTest;
import io.github.v1adv1.qacore.ui.reporting.UiAttachments;
import org.junit.jupiter.api.Test;

@UiTest
class UiAttachmentsTest {

    @Test
    void shouldAttachScreenshot(Page page) {
        page.setContent("<h1>Hello Allure</h1>");

        UiAttachments.screenshot(page);
    }
}
