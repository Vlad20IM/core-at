package io.github.v1adv1.qacore.api.contract;

/** Проверки ограничения количества запросов. */
public interface RateLimitTests {

    /** Проверяет превышение допустимого количества запросов. */
    void shouldRejectRequestWhenRateLimitExceeded();
}