package io.github.v1adv1.qacore.api.contract;

/** Стандартные проверки валидации тела запроса. */
public interface BodyValidationTests {

    /** Проверяет отсутствие тела запроса. */
    void shouldRejectRequestWithoutBody();

    /** Проверяет отсутствие обязательного поля. */
    void shouldRejectRequestWithoutRequiredField();

    /** Проверяет невалидное значение поля. */
    void shouldRejectRequestWithInvalidFieldValue();

    /** Проверяет некорректный тип поля. */
    void shouldRejectRequestWithInvalidFieldType();

    /** Проверяет некорректный синтаксис JSON. */
    void shouldRejectRequestWithMalformedJson();
}