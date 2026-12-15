package io.github.v1adv1.qacore.api.contract;

/** Проверки обращения к несуществующим ресурсам. */
public interface NotFoundTests {

    /** Проверяет запрос несуществующего ресурса. */
    void shouldReturnNotFound();
}