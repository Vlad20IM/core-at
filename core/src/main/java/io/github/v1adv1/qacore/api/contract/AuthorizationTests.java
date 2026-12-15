package io.github.v1adv1.qacore.api.contract;

/** Стандартные проверки авторизации. */
public interface AuthorizationTests {

    /** Проверяет запрос без необходимых прав. */
    void shouldRejectRequestWithoutPermissions();

    /** Проверяет ограничение доступа к чужому ресурсу. */
    void shouldRejectAccessToForeignResource();
}