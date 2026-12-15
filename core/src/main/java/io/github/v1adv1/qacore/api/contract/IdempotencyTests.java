package io.github.v1adv1.qacore.api.contract;

/** Стандартные проверки идемпотентности. */
public interface IdempotencyTests {

    /** Проверяет сохранение состояния ресурса при повторном запросе. */
    void shouldPreserveResourceStateOnRepeatedRequest();
}