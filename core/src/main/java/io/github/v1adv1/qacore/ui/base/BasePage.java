package io.github.v1adv1.qacore.ui.base;

import com.microsoft.playwright.Page;
import io.github.v1adv1.qacore.ui.factory.PageFactory;
import io.qameta.allure.Allure;
import lombok.extern.slf4j.Slf4j;

import java.util.function.Consumer;

/**
 * Базовый класс Page Object
 * Поддерживает типизированные переходы между страницами
 */
@Slf4j
public abstract class BasePage<T extends BasePage<T>> extends Core<T> {

    /** Инициализирует объект страницы */
    protected BasePage(Page page) {
        super(page);
    }

    /** Проверяет готовность страницы к работе */
    public abstract void checkLoaded();

    /** Создаёт объект целевой страницы и проверяет её загрузку */
    public final <P extends BasePage<P>> P goToPage(Class<P> pageClass) {
        String title = PageFactory.getPageTitle(pageClass);

        log.debug("Переход на страницу: {}", title);

        return Allure.step(
                "Перейти на страницу «" + title + "»",
                () -> PageFactory.create(page, pageClass)
        );
    }

    /** Выполняет действия внутри компонента с формированием общего шага Allure */
    protected final <C extends BaseComponent<C>> T withComponent(C component, Consumer<C> actions) {
        return Allure.step(component.getTitle(), () -> {
            component.checkLoaded();
            actions.accept(component);
            return self();
        });
    }
}