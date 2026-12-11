package ui;

import ui.annotation.PageInfo;
import ui.annotation.UiTest;
import ui.base.BasePage;
import com.microsoft.playwright.Page;
import ui.factory.PageFactory;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

@UiTest
public class BasePageTest {

    @Test
    void shouldNavigateBetweenPages(Page page) {
        page.setContent("""
                <h1>Login Page</h1>
                <button id="login"
                    onclick="document.querySelector('h1')
                    .textContent = 'Main Page'">
                    Login
                </button>
                """);

        MainPage mainPage = PageFactory
                .create(page, LoginPage.class)
                .clickLogin()
                .goToPage(MainPage.class)
                .checkTitle();

        assertSame(page, mainPage.page());
    }

    @Test
    void shouldRejectTransitionToWrongPage(Page page) {
        page.setContent("<h1>Login Page</h1>");

        LoginPage loginPage = PageFactory.create(page, LoginPage.class);

        assertThrows(
                AssertionError.class,
                () -> loginPage.goToPage(MainPage.class)
        );
    }

    /** Страница авторизации. */
    @PageInfo(title = "Авторизация")
    public static class LoginPage extends BasePage<LoginPage> {
        public LoginPage(Page page) {
            super(page);
        }

        @Override
        public void checkLoaded() {
            assertThat(getElement("h1"))
                    .hasText("Login Page");
        }

        /** Нажимает кнопку авторизации. */
        public LoginPage clickLogin() {
            getElement("#login").click();
            return self();
        }
    }

    /** Главная страница. */
    @PageInfo(title = "Главная страница")
    public static class MainPage extends BasePage<MainPage> {
        public MainPage(Page page) {
            super(page);
        }

        @Override
        public void checkLoaded() {
            assertThat(getElement("h1")).hasText("Main Page");
        }

        /** Проверяет заголовок страницы. */
        public MainPage checkTitle() {
            assertThat(getElement("h1")).hasText("Main Page");
            return self();
        }
    }
}