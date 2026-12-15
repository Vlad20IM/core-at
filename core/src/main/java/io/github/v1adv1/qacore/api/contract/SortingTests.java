package io.github.v1adv1.qacore.api.contract;

/** Стандартные проверки сортировки. */
public interface SortingTests {

    /** Проверяет сортировку по возрастанию. */
    void shouldSortInAscendingOrder();

    /** Проверяет сортировку по убыванию. */
    void shouldSortInDescendingOrder();
}