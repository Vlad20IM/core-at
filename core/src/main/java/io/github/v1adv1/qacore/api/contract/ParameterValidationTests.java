package io.github.v1adv1.qacore.api.contract;

/** Стандартные проверки валидации параметров запроса. */
public interface ParameterValidationTests {

    /** Проверяет отсутствие обязательного параметра. */
    void shouldRejectRequestWithoutRequiredParameter();

    /** Проверяет невалидное значение параметра. */
    void shouldRejectRequestWithInvalidParameterValue();

    /** Проверяет некорректный тип параметра. */
    void shouldRejectRequestWithInvalidParameterType();
}