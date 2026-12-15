package io.github.v1adv1.qacore.api.contract;

/** Стандартные проверки пагинации. */
public interface PaginationTests {

    /** Проверяет получение первой страницы. */
    void shouldReturnFirstPage();

    /** Проверяет получение следующей страницы. */
    void shouldReturnNextPage();

    /** Проверяет запрос страницы за пределами диапазона. */
    void shouldHandlePageOutOfRange();

    /** Проверяет невалидный номер страницы. */
    void shouldRejectInvalidPageNumber();

    /** Проверяет невалидный размер страницы. */
    void shouldRejectInvalidPageSize();
}