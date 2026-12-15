package io.github.v1adv1.qacore.api.contract;

/** Стандартные проверки конфликтов ресурсов. */
public interface ConflictTests {

    /** Проверяет создание дублирующего ресурса. */
    void shouldRejectDuplicateResource();

    /** Проверяет конфликт состояния ресурса. */
    void shouldRejectResourceStateConflict();
}