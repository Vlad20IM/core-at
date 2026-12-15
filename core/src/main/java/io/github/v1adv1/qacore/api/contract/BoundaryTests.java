package io.github.v1adv1.qacore.api.contract;

/** Стандартные проверки граничных значений. */
public interface BoundaryTests {

    /** Проверяет минимальное допустимое значение. */
    void shouldAcceptMinimumValue();

    /** Проверяет максимальное допустимое значение. */
    void shouldAcceptMaximumValue();

    /** Проверяет значение ниже допустимого минимума. */
    void shouldRejectValueBelowMinimum();

    /** Проверяет значение выше допустимого максимума. */
    void shouldRejectValueAboveMaximum();
}