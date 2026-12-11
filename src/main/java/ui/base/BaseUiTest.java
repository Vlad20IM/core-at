package ui.base;

import com.microsoft.playwright.Page;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.extension.ExtendWith;
import ui.annotation.UiTest;
import ui.extension.UiTestLifecycleExtension;
import ui.factory.PageFactory;
import io.qameta.allure.Allure;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;

/**
 * Базовый класс UI-тестов
 * Предоставляет доступ к странице и открытие Page Object
 */
@Slf4j
@UiTest
@TestInstance(TestInstance.Lifecycle.PER_METHOD)
@ExtendWith(UiTestLifecycleExtension.class)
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

        log.debug("Открытие страницы: {}", title);

        return Allure.step(
                "Открыть страницу «" + title + "»",
                () -> {
                    page.navigate(path);
                    return PageFactory.create(page, pageClass);
                }
        );
    }
}
