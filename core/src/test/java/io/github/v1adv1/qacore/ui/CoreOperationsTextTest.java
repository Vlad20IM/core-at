package io.github.v1adv1.qacore.ui;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import io.github.v1adv1.qacore.ui.annotation.UiTest;
import io.github.v1adv1.qacore.ui.base.Core;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static com.microsoft.playwright.assertions
        .PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@UiTest
class CoreOperationsTextTest {

    @BeforeEach
    void preparePage(Page page) {
        page.setContent("""
                <ul>
                    <li><span>Risk 1</span></li>
                    <li><span>Risk 10</span></li>
                    <li>risk 1</li>
                    <li>  Risk    2  </li>
                    <li>Risk
                        3</li>
                    <li>Risk (4)</li>
                    <li>Risk + 5</li>
                    <li>Risk $100</li>
                    <li>Duplicate</li>
                    <li>Duplicate</li>
                </ul>
                """);
    }

    @ParameterizedTest
    @CsvSource({
            "Risk 1, 1",
            "Risk 10, 1",
            "risk 1, 1",
            "RISK 1, 0",
            "Risk 2, 1",
            "Risk    2, 1",
            "Risk 3, 1",
            "Risk (4), 1",
            "Risk + 5, 1",
            "Risk $100, 1",
            "Duplicate, 2",
            "Unknown, 0"
    })
    void shouldFindExactText(
            String text, int expectedCount, Page page) {

        ExampleObject object = new ExampleObject(page);

        assertThat(object.fetchListItemEqualsText("li", text))
                .hasCount(expectedCount);
    }

    @ParameterizedTest
    @CsvSource({
            "Risk 1, 2",
            "risk 1, 1",
            "RISK, 0",
            "Risk, 7",
            "Risk 2, 1",
            "(4), 1",
            "+ 5, 1",
            "$100, 1",
            "Duplicate, 2",
            "Unknown, 0"
    })
    void shouldFindPartialText(
            String text, int expectedCount, Page page) {

        ExampleObject object = new ExampleObject(page);

        assertThat(object.fetchListItemContainsText("li", text))
                .hasCount(expectedCount);
    }

    @Test
    void shouldReturnParentElement(Page page) {
        ExampleObject object = new ExampleObject(page);

        assertThat(
                object.fetchListItemEqualsText("li", "Risk 1")
                        .locator("span")
        ).hasText("Risk 1");
    }

    @Test
    void shouldPreserveStrictMode(Page page) {
        ExampleObject object = new ExampleObject(page);

        PlaywrightException exception = assertThrows(
                PlaywrightException.class,
                () -> object.clickOnListItemEqualsText(
                        "li", "Duplicate"
                )
        );

        assertTrue(
                exception.getMessage()
                        .contains("strict mode violation")
        );
    }

    /** Тестовый UI-объект. */
    private static class ExampleObject extends Core<ExampleObject> {

        protected ExampleObject(Page page) {
            super(page);
        }
    }
}