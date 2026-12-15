package io.github.v1adv1.qacore.api.contract;

/** Проверки поддерживаемых форматов данных. */
public interface MediaTypeTests {

    /** Проверяет неподдерживаемый Content-Type. */
    void shouldRejectUnsupportedContentType();

    /** Проверяет неподдерживаемый Accept. */
    void shouldRejectUnsupportedAccept();
}