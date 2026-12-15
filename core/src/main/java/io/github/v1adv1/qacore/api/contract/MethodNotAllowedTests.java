package io.github.v1adv1.qacore.api.contract;

/** Проверки поддерживаемых HTTP-методов. */
public interface MethodNotAllowedTests {

    /** Проверяет использование неподдерживаемого HTTP-метода. */
    void shouldRejectUnsupportedHttpMethod();
}