package ui.base;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import org.assertj.core.api.Assertions;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** Общие операции страниц и компонентов */
public interface CoreOperations<T extends Core<T>> {

    /** Возвращает страницу текущего теста. */
    Page page();

    /** Возвращает текущий объект для fluent-цепочек. */
    T self();

    /** Возвращает область поиска элементов. Для страницы — весь документ, для компонента — его корень.
     */
    Locator scope();

    /** Возвращает локатор элемента без принудительного ожидания. */
    default Locator getElement(String selector) {
        return scope().locator(selector);
    }

    /** Возвращает локатор вложенного элемента. */
    default Locator getElement(Locator parent, String selector) {
        return parent.locator(selector);
    }

    /** Возвращает локатор списка элементов. */
    default Locator getList(String selector) {
        return getElement(selector);
    }

    /** Проверяет отсутствие элементов в списке. */
    default T checkListIsEmpty(String selector) {
        assertThat(getList(selector)).hasCount(0);
        return self();
    }

    /** Возвращает элемент списка с точным текстом. */
    default Locator fetchListItemEqualsText(String selector, String text) {
        return getList(selector).and(
                scope().getByText(
                        text,
                        new Locator.GetByTextOptions()
                                .setExact(true)
                )
        );
    }

    /** Возвращает элемент списка, содержащий текст. */
    default Locator fetchListItemContainsText(String selector, String text) {
        return getList(selector).filter(new Locator.FilterOptions().setHasText(text));
    }

    /** Нажимает на элемент списка с точным текстом. */
    default T clickOnListItemEqualsText(String selector, String text) {
        fetchListItemEqualsText(selector, text).click();
        return self();
    }

    /** Нажимает на элемент списка, содержащий текст. */
    default T clickOnListItemContainsText(String selector, String text) {
        fetchListItemContainsText(selector, text).click();
        return self();
    }

    /** Проверяет равенство значений. */
    default <V> T compareValues(V actual, V expected, String message) {
        Assertions.assertThat(actual).as(message).isEqualTo(expected);
        return self();
    }

    /** Проверяет неравенство значений. */
    default <V> T compareNotEquals(V actual, V expected, String message) {
        Assertions.assertThat(actual).as(message).isNotEqualTo(expected);
        return self();
    }
}