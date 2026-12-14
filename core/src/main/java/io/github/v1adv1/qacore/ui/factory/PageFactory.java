package io.github.v1adv1.qacore.ui.factory;

import com.microsoft.playwright.Page;
import io.github.v1adv1.qacore.ui.annotation.PageInfo;
import io.github.v1adv1.qacore.ui.base.BasePage;

import java.lang.reflect.InvocationTargetException;
import java.util.Objects;

/** Создаёт Page Object и проверяет готовность страницы */
public final class PageFactory {

    private PageFactory() {
    }

    /** Создаёт экземпляр страницы и проверяет её загрузку */
    public static <T extends BasePage<T>> T create(Page page, Class<T> pageClass) {

        Objects.requireNonNull(page);

        getPageTitle(pageClass);

        T instance = instantiate(page, pageClass);

        instance.checkLoaded();

        return instance;
    }

    /** Возвращает название страницы из аннотации PageInfo */
    public static String getPageTitle(Class<? extends BasePage<?>> pageClass) {
        Objects.requireNonNull(pageClass);

        PageInfo info = pageClass.getAnnotation(PageInfo.class);

        if (info == null) {
            throw new IllegalStateException(
                    "Аннотация @PageInfo отсутствует: "
                            + pageClass.getSimpleName()
            );
        }

        if (info.title().isBlank()) {
            throw new IllegalStateException(
                    "Название страницы не заполнено: "
                            + pageClass.getSimpleName()
            );
        }

        return info.title();
    }

    /** Создаёт экземпляр страницы через Reflection */
    private static <T extends BasePage<T>> T instantiate(Page page, Class<T> pageClass) {
        try {
            return pageClass
                    .getConstructor(Page.class)
                    .newInstance(page);

        } catch (InvocationTargetException e) {
            throw new IllegalStateException(
                    "Ошибка конструктора страницы: "
                            + pageClass.getSimpleName(),
                    e.getCause()
            );

        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(
                    "Не удалось создать страницу: "
                            + pageClass.getSimpleName()
                            + ". Требуется public-конструктор с Page",
                    e
            );
        }
    }
}