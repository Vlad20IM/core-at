package ui.base;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import io.qameta.allure.Allure;

import java.util.Objects;

/**
 * Базовый класс UI-объектов.
 * Хранит страницу и поддерживает fluent-цепочки
 */
public abstract class Core<T extends Core<T>> implements CoreOperations<T> {

    protected final Page page;

    /** Инициализирует UI-объект */
    protected Core(Page page) {
        this.page = Objects.requireNonNull(page);
    }

    /** Возвращает страницу текущего теста. */
    @Override
    public final Page page() {
        return page;
    }

    /** Возвращает текущий объект для fluent-цепочек */
    @Override
    @SuppressWarnings("unchecked")
    public final T self() {
        return (T) this;
    }

    /** Возвращает корневую область поиска элементов */
    @Override
    public Locator scope() {
        return page.locator("html");
    }

    /** Выполняет действие с формированием шага Allure */
    protected final T step(String title, Runnable action) {
        return Allure.step(title, () -> {
            action.run();
            return self();
        });
    }

    /** Выполняет действие с формированием шага Allure и возвращает полученное значение */
    protected final <R> R stepWithResult(String title, java.util.function.Supplier<R> action) {
        return Allure.step(title, () -> action.get());
    }
}