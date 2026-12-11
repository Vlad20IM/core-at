package ui;

import ui.annotation.UiTest;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.fail;

@UiTest
class UiArtifactsExtensionTest {

    @Test
    void shouldAttachScreenshotOnFailure(Page page) {
        page.setContent("<h1>Failed UI Test</h1>");
        fail("Проверка автоматического скриншота");
    }

    @Test
    void shouldNotAttachScreenshotOnSuccess(Page page) {
        page.setContent("<h1>Successful UI Test</h1>");
    }
}