package ui;

import ui.annotation.UiTest;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.fail;

@UiTest
class UiAfterEachFailureTest {

    @Test
    void test(Page page) {
        page.setContent("<h1>AfterEach failure</h1>");
    }

    @AfterEach
    void tearDown() {
        fail("Ошибка завершения теста");
    }
}