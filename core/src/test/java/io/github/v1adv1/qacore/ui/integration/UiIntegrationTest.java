package io.github.v1adv1.qacore.ui.integration;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Route;
import io.github.v1adv1.qacore.ui.base.BaseUiTest;
import io.github.v1adv1.qacore.ui.integration.pages.LoginPage;
import io.github.v1adv1.qacore.ui.integration.pages.RisksPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Проверяет совместную работу компонентов UI Core.
 */
public class UiIntegrationTest extends BaseUiTest {

    @BeforeEach
    void prepareApplication() {
        page.route("**/login", route -> route.fulfill(
                new Route.FulfillOptions()
                        .setContentType("text/html")
                        .setBody("""
                                <h1>Login</h1>
                                <input id="username">
                                <button id="login"
                                    onclick="
                                        sessionStorage.setItem(
                                            'username',
                                            document.querySelector(
                                                '#username'
                                            ).value
                                        );
                                        location.href = '/risks';
                                    ">
                                    Login
                                </button>
                                """)
        ));

        page.route("**/risks", route -> route.fulfill(
                new Route.FulfillOptions()
                        .setContentType("text/html")
                        .setBody("""
                                <h1>Risks</h1>
                                <div id="current-user"></div>

                                <div id="risks-table">
                                    <input class="name">
                                    <input class="impact">
                                </div>

                                <button id="save"
                                    onclick="
                                        document.querySelector(
                                            '#notification'
                                        ).textContent = 'Saved';
                                    ">
                                    Save
                                </button>

                                <div id="notification"></div>

                                <script>
                                    document.querySelector(
                                        '#current-user'
                                    ).textContent =
                                        sessionStorage.getItem(
                                            'username'
                                        );
                                </script>
                                """)
        ));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 5, 6})
    void shouldEditRisk(
            int id,
            Playwright playwright,
            Browser browser,
            BrowserContext context) {

        String username = "user-" + id;
        String riskName = "Risk-" + id;
        String impact = "Impact-" + id;

        assertEquals(1, browser.contexts().size());
        assertEquals(1, context.pages().size());
        assertTrue(context.cookies().isEmpty());

        System.out.printf(
                "Test: %d | Thread: %s | Playwright: %d "
                        + "| Browser: %d | Context: %d | Page: %d%n",
                id,
                Thread.currentThread().getName(),
                System.identityHashCode(playwright),
                System.identityHashCode(browser),
                System.identityHashCode(context),
                System.identityHashCode(page)
        );

        openPage("/login", LoginPage.class)
                .enterUsername(username)
                .clickLogin()
                .goToPage(RisksPage.class)
                .checkUsername(username)
                .table(table -> table
                        .checkName("")
                        .checkImpact("")
                        .editName(riskName)
                        .editImpact(impact)
                        .checkName(riskName)
                        .checkImpact(impact)
                )
                .clickSave()
                .checkSuccessNotification();
    }
}
