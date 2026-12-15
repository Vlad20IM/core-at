package io.github.v1adv1.qacore.api.specification;

import io.github.v1adv1.qacore.api.config.ApiConfig;
import io.github.v1adv1.qacore.config.ConfigLoader;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.specification.RequestSpecification;

import java.util.Objects;

import static io.restassured.config.HttpClientConfig.httpClientConfig;
import static io.restassured.config.RedirectConfig.redirectConfig;

/** Фабрика базовых спецификаций HTTP запросов */
public final class RequestSpecFactory {

    private RequestSpecFactory() {}

    /** Создаёт спецификацию с настройками проекта. */
    public static RequestSpecification create() {
        return create(ConfigLoader.load(ApiConfig.class));
    }

    /** Создаёт спецификацию с переданной конфигурацией. */
    public static RequestSpecification create(ApiConfig config) {
        Objects.requireNonNull(config);

        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setConfig(createRestAssuredConfig(config));

        if (config.relaxedHttpsValidation()) {
            builder.setRelaxedHTTPSValidation();
        }

        if (config.loggingEnabled()) {
            builder.addFilter(new RequestLoggingFilter());
            builder.addFilter(new ResponseLoggingFilter());
        }

        if (config.allureEnabled()) {
            builder.addFilter(new AllureRestAssured());
        }

        return builder.build();
    }

    /** Формирует инфраструктурные настройки RestAssured. */
    private static RestAssuredConfig createRestAssuredConfig(ApiConfig config) {
        return RestAssuredConfig.config()
                .httpClient(httpClientConfig()
                        .setParam("http.connection.timeout", config.connectionTimeout())
                        .setParam("http.socket.timeout", config.socketTimeout()))
                .redirect(redirectConfig().followRedirects(config.followRedirects()));
    }
}