package io.github.v1adv1.qacore.ui;

import com.microsoft.playwright.Page;
import io.github.v1adv1.qacore.ui.annotation.UiTest;
import io.github.v1adv1.qacore.ui.base.Core;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions
        .PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertSame;

@UiTest
class CoreOperationsTest {

    @Test
    void shouldSupportCommonOperations(Page page) {
        page.setContent("""
                <ul>
                    <li>Apple</li>
                    <li>Apple Juice</li>
                    <li>Banana</li>
                </ul>

                <div id="empty"></div>
                """);

        ExampleObject object = new ExampleObject(page);

        assertThat(object.getList("li"))
                .hasCount(3);

        assertThat(
                object.fetchListItemEqualsText("li", "Apple")
        ).hasText("Apple");

        assertThat(
                object.fetchListItemContainsText("li", "Juice")
        ).hasText("Apple Juice");

        ExampleObject result = object
                .checkListIsEmpty("#empty li")
                .compareValues(10, 10, "Значения не равны")
                .compareNotEquals(10, 20, "Значения равны");

        assertSame(object, result);
    }

    private static class ExampleObject extends Core<ExampleObject> {
        protected ExampleObject(Page page) {
            super(page);
        }
    }
}