package io.github.v1adv1.qacore.api.contract;

/** Стандартные проверки аутентификации. */
public interface AuthenticationTests {

    /** Проверяет запрос без токена. */
    void shouldRejectRequestWithoutToken();

    /** Проверяет запрос с невалидным токеном. */
    void shouldRejectRequestWithInvalidToken();

    /** Проверяет запрос с просроченным токеном. */
    void shouldRejectRequestWithExpiredToken();
}