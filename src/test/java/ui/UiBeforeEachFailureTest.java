package ui;

import ui.annotation.UiTest;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.fail;

@UiTest
class UiBeforeEachFailureTest {

    @BeforeEach
    void setUp(Page page) {
        page.setContent("<h1>BeforeEach failure</h1>");
        fail("Ошибка подготовки теста");
    }

    @Test
    void test() {
    }
}
