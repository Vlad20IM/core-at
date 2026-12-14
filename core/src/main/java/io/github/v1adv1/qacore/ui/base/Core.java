package io.github.v1adv1.qacore.ui.base;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.Objects;

/**
 * Базовый класс для страниц и UI-компонентов.
 * Предоставляет доступ к Page и поддержку Fluent API.
 */
public abstract class Core<T extends Core<T>> implements CoreOperations<T> {

    protected final Page page;

    protected Core(Page page) {
        this.page = Objects.requireNonNull(page);
    }

    /**
     * Возвращает текущую страницу Playwright.
     */
    @Override
    public final Page page() {
        return page;
    }

    /**
     * Возвращает текущий объект для построения цепочек вызовов.
     */
    @Override
    @SuppressWarnings("unchecked")
    public final T self() {
        return (T) this;
    }

    /**
     * Возвращает область поиска элементов.
     */
    @Override
    public Locator scope() {
        return page.locator("html");
    }
}