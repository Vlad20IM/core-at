package io.github.v1adv1.qacore.api.config;

import org.aeonbits.owner.Config;

/** Конфигурация API-автоматизации. */
public interface ApiConfig extends Config {

    /** Возвращает таймаут подключения в миллисекундах. */
    @Key("api.connection-timeout")
    @DefaultValue("10000")
    int connectionTimeout();

    /** Возвращает таймаут ожидания данных в миллисекундах. */
    @Key("api.socket-timeout")
    @DefaultValue("30000")
    int socketTimeout();

    /** Определяет необходимость ослабления проверки HTTPS. */
    @Key("api.relaxed-https-validation")
    @DefaultValue("false")
    boolean relaxedHttpsValidation();

    /** Определяет необходимость логирования запросов и ответов. */
    @Key("api.logging.enabled")
    @DefaultValue("true")
    boolean loggingEnabled();

    /** Определяет необходимость прикрепления данных к Allure. */
    @Key("api.allure.enabled")
    @DefaultValue("true")
    boolean allureEnabled();

    /** Определяет необходимость следования редиректам. */
    @Key("api.follow-redirects")
    @DefaultValue("true")
    boolean followRedirects();
}