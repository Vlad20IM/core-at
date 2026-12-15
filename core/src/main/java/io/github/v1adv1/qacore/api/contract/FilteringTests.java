package io.github.v1adv1.qacore.api.contract;

/** Стандартные проверки фильтрации. */
public interface FilteringTests {

    /** Проверяет фильтрацию по одному параметру. */
    void shouldFilterBySingleParameter();

    /** Проверяет фильтрацию по нескольким параметрам. */
    void shouldFilterByMultipleParameters();

    /** Проверяет отсутствие результатов фильтрации. */
    void shouldReturnEmptyResultWhenNothingMatches();
}