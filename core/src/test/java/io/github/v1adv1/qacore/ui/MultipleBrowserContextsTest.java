package io.github.v1adv1.qacore.ui;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.Cookie;
import io.github.v1adv1.qacore.ui.annotation.UiTest;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;

@UiTest
class MultipleBrowserContextsTest {

    /**
     * Проверяет изоляцию нескольких браузерных
     * контекстов в рамках одного теста.
     */
    @Test
    void shouldIsolateMultipleBrowserContexts(
            Browser browser,
            BrowserContext context,
            Page page
    ) {
        page.setContent("<h1>Administrator</h1>");

        context.addCookies(List.of(
                new Cookie("role", "admin")
                        .setUrl("https://example.com")
        ));

        try (BrowserContext secondContext = browser.newContext()) {
            Page secondPage = secondContext.newPage();

            secondPage.setContent("<h1>Auditor</h1>");

            assertThat(secondContext.cookies()).isEmpty();

            secondContext.addCookies(List.of(
                    new Cookie("role", "auditor")
                            .setUrl("https://example.com")
            ));

            assertThat(secondContext).isNotSameAs(context);
            Assertions.assertThat(secondPage).isNotSameAs(page);

            assertThat(browser.contexts())
                    .containsExactlyInAnyOrder(context, secondContext);

            assertThat(context.cookies())
                    .extracting(cookie -> cookie.value)
                    .containsExactly("admin");

            assertThat(secondContext.cookies())
                    .extracting(cookie -> cookie.value)
                    .containsExactly("auditor");

            assertThat(page.locator("h1"))
                    .hasText("Administrator");

            assertThat(secondPage.locator("h1"))
                    .hasText("Auditor");
        }

        assertThat(browser.contexts()).containsExactly(context);
        assertThat(page.isClosed()).isFalse();

        assertThat(page.locator("h1"))
                .hasText("Administrator");
    }
}