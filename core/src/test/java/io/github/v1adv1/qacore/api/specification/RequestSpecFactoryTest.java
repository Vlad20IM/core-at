package io.github.v1adv1.qacore.api.specification;

import io.github.v1adv1.qacore.api.config.ApiConfig;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.SpecificationQuerier;
import org.aeonbits.owner.ConfigFactory;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class RequestSpecFactoryTest {

    private final ApiConfig config = ConfigFactory.create(ApiConfig.class);

    @Test
    void shouldCreateSpecificationWithoutConfiguredUrl() {
        assertThat(RequestSpecFactory.create(config)).isNotNull();
    }

    @Test
    void shouldApplyDefaultTimeouts() {
        var spec = SpecificationQuerier.query(RequestSpecFactory.create(config));
        var params = spec.getConfig().getHttpClientConfig().params();

        assertThat(params.get("http.connection.timeout")).isEqualTo(10000);
        assertThat(params.get("http.socket.timeout")).isEqualTo(30000);
    }

    @Test
    void shouldApplyCustomTimeouts() {
        ApiConfig customConfig = ConfigFactory.create(
                ApiConfig.class,
                Map.of(
                        "api.connection-timeout", "5000",
                        "api.socket-timeout", "15000"
                )
        );

        var spec = SpecificationQuerier.query(RequestSpecFactory.create(customConfig));
        var params = spec.getConfig().getHttpClientConfig().params();

        assertThat(params.get("http.connection.timeout")).isEqualTo(5000);
        assertThat(params.get("http.socket.timeout")).isEqualTo(15000);
    }

    @Test
    void shouldEnableRedirectsByDefault() {
        var spec = SpecificationQuerier.query(RequestSpecFactory.create(config));

        assertThat(spec.getConfig()
                .getRedirectConfig()
                .followsRedirects())
                .isTrue();
    }

    @Test
    void shouldDisableRedirects() {
        ApiConfig customConfig = ConfigFactory.create(
                ApiConfig.class,
                Map.of("api.follow-redirects", "false")
        );

        var spec = SpecificationQuerier.query(RequestSpecFactory.create(customConfig));

        assertThat(spec.getConfig()
                .getRedirectConfig()
                .followsRedirects())
                .isFalse();
    }

    @Test
    void shouldCreateIndependentSpecifications() {
        RequestSpecification first = RequestSpecFactory.create(config);

        first.header("X-Test-Header", "first");
        first.queryParam("id", 1);

        RequestSpecification second = RequestSpecFactory.create(config);

        assertThat(first).isNotSameAs(second);

        var secondSpec = SpecificationQuerier.query(second);

        assertThat(secondSpec.getHeaders().hasHeaderWithName("X-Test-Header")).isFalse();
        assertThat(secondSpec.getQueryParams()).doesNotContainKey("id");
    }

    @Test
    void shouldAllowConsumerToCustomizeSpecification() {
        var spec = SpecificationQuerier.query(
                RequestSpecFactory.create(config)
                        .baseUri("https://risks.example.com")
                        .basePath("/api/v1")
                        .contentType(ContentType.JSON)
                        .accept(ContentType.JSON)
                        .header("X-Service", "risks")
        );

        var params = spec.getConfig().getHttpClientConfig().params();

        assertThat(spec.getBaseUri()).isEqualTo("https://risks.example.com");
        assertThat(spec.getBasePath()).isEqualTo("/api/v1");
        assertThat(spec.getContentType()).isEqualTo("application/json");
        assertThat(spec.getHeaders().getValue("Accept")).contains("application/json");
        assertThat(spec.getHeaders().getValue("X-Service")).isEqualTo("risks");
        assertThat(params.get("http.connection.timeout")).isEqualTo(10000);
        assertThat(params.get("http.socket.timeout")).isEqualTo(30000);
    }

    @Test
    void shouldEnableAllureByDefault() {
        var spec = SpecificationQuerier.query(RequestSpecFactory.create(config));

        assertThat(spec.getDefinedFilters())
                .filteredOn(AllureRestAssured.class::isInstance)
                .hasSize(1);
    }

    @Test
    void shouldDisableAllure() {
        ApiConfig customConfig = ConfigFactory.create(
                ApiConfig.class,
                Map.of("api.allure.enabled", "false")
        );

        var spec = SpecificationQuerier.query(RequestSpecFactory.create(customConfig));

        assertThat(spec.getDefinedFilters()).noneMatch(AllureRestAssured.class::isInstance);
    }

    @Test
    void shouldCreateIndependentAllureFilters() {
        var firstSpec = SpecificationQuerier.query(RequestSpecFactory.create(config));
        var secondSpec = SpecificationQuerier.query(RequestSpecFactory.create(config));

        var firstFilter = firstSpec.getDefinedFilters()
                .stream()
                .filter(AllureRestAssured.class::isInstance)
                .findFirst()
                .orElseThrow();

        var secondFilter = secondSpec.getDefinedFilters()
                .stream()
                .filter(AllureRestAssured.class::isInstance)
                .findFirst()
                .orElseThrow();

        assertThat(firstFilter).isNotSameAs(secondFilter);
    }

    @Test
    void shouldEnableRequestLoggingByDefault() {
        var spec = SpecificationQuerier.query(RequestSpecFactory.create(config));

        assertThat(spec.getDefinedFilters())
                .filteredOn(RequestLoggingFilter.class::isInstance)
                .hasSize(1);
    }

    @Test
    void shouldEnableResponseLoggingByDefault() {
        var spec = SpecificationQuerier.query(RequestSpecFactory.create(config));

        assertThat(spec.getDefinedFilters())
                .filteredOn(ResponseLoggingFilter.class::isInstance)
                .hasSize(1);
    }

    @Test
    void shouldDisableRequestLogging() {
        ApiConfig customConfig = ConfigFactory.create(
                ApiConfig.class,
                Map.of("api.logging.enabled", "false")
        );

        var spec = SpecificationQuerier.query(RequestSpecFactory.create(customConfig));

        assertThat(spec.getDefinedFilters())
                .noneMatch(RequestLoggingFilter.class::isInstance);
    }

    @Test
    void shouldDisableResponseLogging() {
        ApiConfig customConfig = ConfigFactory.create(
                ApiConfig.class,
                Map.of("api.logging.enabled", "false")
        );

        var spec = SpecificationQuerier.query(RequestSpecFactory.create(customConfig));

        assertThat(spec.getDefinedFilters())
                .noneMatch(ResponseLoggingFilter.class::isInstance);
    }

    @Test
    void shouldCreateIndependentRequestLoggingFilters() {
        var first = SpecificationQuerier.query(RequestSpecFactory.create(config));
        var second = SpecificationQuerier.query(RequestSpecFactory.create(config));

        var firstFilter = first.getDefinedFilters()
                .stream()
                .filter(RequestLoggingFilter.class::isInstance)
                .findFirst()
                .orElseThrow();

        var secondFilter = second.getDefinedFilters()
                .stream()
                .filter(RequestLoggingFilter.class::isInstance)
                .findFirst()
                .orElseThrow();

        assertThat(firstFilter).isNotSameAs(secondFilter);
    }

    @Test
    void shouldCreateIndependentResponseLoggingFilters() {
        var first = SpecificationQuerier.query(RequestSpecFactory.create(config));
        var second = SpecificationQuerier.query(RequestSpecFactory.create(config));

        var firstFilter = first.getDefinedFilters()
                .stream()
                .filter(ResponseLoggingFilter.class::isInstance)
                .findFirst()
                .orElseThrow();

        var secondFilter = second.getDefinedFilters()
                .stream()
                .filter(ResponseLoggingFilter.class::isInstance)
                .findFirst()
                .orElseThrow();

        assertThat(firstFilter).isNotSameAs(secondFilter);
    }

    @Test
    void shouldEnableAllureWhenLoggingDisabled() {
        ApiConfig customConfig = ConfigFactory.create(
                ApiConfig.class,
                Map.of("api.logging.enabled", "false")
        );

        var spec = SpecificationQuerier.query(RequestSpecFactory.create(customConfig));

        assertThat(spec.getDefinedFilters())
                .filteredOn(AllureRestAssured.class::isInstance)
                .hasSize(1);
    }

    @Test
    void shouldEnableLoggingWhenAllureDisabled() {
        ApiConfig customConfig = ConfigFactory.create(
                ApiConfig.class,
                Map.of("api.allure.enabled", "false")
        );

        var spec = SpecificationQuerier.query(RequestSpecFactory.create(customConfig));

        assertThat(spec.getDefinedFilters())
                .anyMatch(RequestLoggingFilter.class::isInstance)
                .anyMatch(ResponseLoggingFilter.class::isInstance);
    }
}