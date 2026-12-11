package ui.base;

import com.microsoft.playwright.Page;
import ui.annotation.UiTest;
import ui.factory.PageFactory;
import io.qameta.allure.Allure;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;

/**
 * Базовый класс UI-тестов.
 * Предоставляет доступ к странице и открытие Page Object.
 */
@UiTest
@TestInstance(TestInstance.Lifecycle.PER_METHOD)
public abstract class BaseUiTest {

    protected Page page;

    /** Получает страницу Playwright текущего теста */
    @BeforeEach
    protected final void initializePage(Page page) {
        this.page = page;
    }

    /** Открывает страницу и проверяет её готовность */
    protected final <T extends BasePage<T>> T openPage(String path, Class<T> pageClass) {

        String title = PageFactory.getPageTitle(pageClass);

        return Allure.step(
                "Открыть страницу «" + title + "»",
                () -> {
                    page.navigate(path);
                    return PageFactory.create(page, pageClass);
                }
        );
    }
}
