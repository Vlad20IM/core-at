package io.github.v1adv1.qacore.api.contract;

/** Стандартные проверки обработки серверных ошибок. */
public interface ErrorHandlingTests {

    /** Проверяет обработку внутренней ошибки сервиса. */
    void shouldHandleInternalServerError();

    /** Проверяет обработку недоступности зависимого сервиса. */
    void shouldHandleUnavailableDependency();
}