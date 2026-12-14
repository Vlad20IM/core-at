package io.github.v1adv1.qacore.ui.base;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import io.github.v1adv1.qacore.ui.annotation.ComponentInfo;

import java.util.Objects;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Базовый класс переиспользуемых UI-компоненто
 */
public abstract class BaseComponent<T extends BaseComponent<T>> extends Core<T> {

    protected final Locator root;

    /** Создаёт компонент по корневому селектору */
    protected BaseComponent(Page page, String selector) {
        this(page, page.locator(selector));
    }

    /** Создаёт компонент по готовому локатору */
    protected BaseComponent(Page page, Locator root) {
        super(page);
        this.root = Objects.requireNonNull(root);
    }

    /** Возвращает область поиска элементов компонента */
    @Override
    public final Locator scope() {
        return root;
    }

    /** Возвращает название компонента для отчётности */
    public final String getTitle() {
        ComponentInfo info = getClass().getAnnotation(ComponentInfo.class);
        if (info == null || info.title().isBlank()) return getClass().getSimpleName();
        return info.title();
    }

    /** Проверяет готовность компонента к работе */
    public void checkLoaded() {
        assertThat(root).isVisible();
    }
}