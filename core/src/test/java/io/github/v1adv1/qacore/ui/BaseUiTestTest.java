package io.github.v1adv1.qacore.ui;

import com.microsoft.playwright.Page;
import io.github.v1adv1.qacore.ui.annotation.PageInfo;
import io.github.v1adv1.qacore.ui.base.BasePage;
import io.github.v1adv1.qacore.ui.base.BaseUiTest;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertSame;

public class BaseUiTestTest extends BaseUiTest {

    @Test
    void shouldOpenPage() {

        page.route("**/login", route -> route.fulfill(
                new com.microsoft.playwright.Route.FulfillOptions()
                        .setContentType("text/html")
                        .setBody("""
                                <h1>Login Page</h1>
                                <input id="username">
                                <input id="password">
                                """)
        ));

        LoginPage loginPage = openPage("/login", LoginPage.class)
                .enterUsername("admin")
                .enterPassword("password")
                .checkUsername("admin");

        assertSame(page, loginPage.page());
    }

    /** Страница авторизации. */
    @PageInfo(title = "Авторизация")
    public static class LoginPage extends BasePage<LoginPage> {

        public LoginPage(Page page) {
            super(page);
        }

        @Override
        public void checkLoaded() {
            assertThat(getElement("h1")).hasText("Login Page");
        }

        /** Вводит имя пользователя. */
        public LoginPage enterUsername(String username) {
            getElement("#username").fill(username);
            return self();
        }

        /** Вводит пароль. */
        public LoginPage enterPassword(String password) {
            getElement("#password").fill(password);
            return self();
        }

        /** Проверяет имя пользователя. */
        public LoginPage checkUsername(String username) {
            assertThat(getElement("#username"))
                    .hasValue(username);

            return self();
        }
    }
}