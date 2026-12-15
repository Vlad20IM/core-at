package io.github.v1adv1.qacore.api.integration;

import com.github.tomakehurst.wiremock.WireMockServer;
import io.github.v1adv1.qacore.api.config.ApiConfig;
import io.github.v1adv1.qacore.api.contract.SuccessTests;
import io.github.v1adv1.qacore.api.specification.RequestSpecFactory;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.aeonbits.owner.ConfigFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.SocketTimeoutException;
import java.util.Map;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.put;
import static com.github.tomakehurst.wiremock.client.WireMock.patch;
import static com.github.tomakehurst.wiremock.client.WireMock.delete;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.equalToJson;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static io.github.v1adv1.qacore.api.specification.ResponseSpecs.*;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.equalTo;

/** Интеграционные проверки выполнения HTTP-запросов. */
class ApiIntegrationTest implements SuccessTests {

    private WireMockServer server;

    private final ApiConfig config = ConfigFactory.create(
            ApiConfig.class,
            Map.of(
                    "api.logging.enabled", "false",
                    "api.allure.enabled", "false"
            )
    );

    @BeforeEach
    void setUp() {
        server = new WireMockServer(options().dynamicPort());
        server.start();
    }

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop();
        }
    }

    private RequestSpecification request() {
        return request(config);
    }

    private RequestSpecification request(ApiConfig apiConfig) {
        return given()
                .spec(RequestSpecFactory.create(apiConfig))
                .baseUri(server.baseUrl());
    }

    @Test
    @Override
    public void shouldExecuteRequestSuccessfully() {
        server.stubFor(get(urlEqualTo("/resources/1"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {"id": 1, "name": "Resource"}
                                """)));

        request()
                .get("/resources/1")
                .then()
                .spec(okJson())
                .body("id", equalTo(1))
                .body("name", equalTo("Resource"));
    }

    @Test
    void shouldExecutePostRequest() {
        String body = """
                {"name": "New resource"}
                """;

        server.stubFor(post(urlEqualTo("/resources"))
                .withRequestBody(equalToJson(body))
                .willReturn(aResponse()
                        .withStatus(201)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {"id": 1, "name": "New resource"}
                                """)));

        request()
                .contentType(ContentType.JSON)
                .body(body)
                .post("/resources")
                .then()
                .spec(createdJson())
                .body("id", equalTo(1))
                .body("name", equalTo("New resource"));
    }

    @Test
    void shouldExecutePutRequest() {
        String body = """
                {"id": 1, "name": "Updated resource"}
                """;

        server.stubFor(put(urlEqualTo("/resources/1"))
                .withRequestBody(equalToJson(body))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(body)));

        request()
                .contentType(ContentType.JSON)
                .body(body)
                .put("/resources/1")
                .then()
                .spec(okJson())
                .body("name", equalTo("Updated resource"));
    }

    @Test
    void shouldExecutePatchRequest() {
        String body = """
                {"name": "Patched resource"}
                """;

        server.stubFor(patch(urlEqualTo("/resources/1"))
                .withRequestBody(equalToJson(body))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {"id": 1, "name": "Patched resource"}
                                """)));

        request()
                .contentType(ContentType.JSON)
                .body(body)
                .patch("/resources/1")
                .then()
                .spec(okJson())
                .body("name", equalTo("Patched resource"));
    }

    @Test
    void shouldExecuteDeleteRequest() {
        server.stubFor(delete(urlEqualTo("/resources/1"))
                .willReturn(aResponse().withStatus(204)));

        request()
                .delete("/resources/1")
                .then()
                .spec(noContent());
    }

    @Test
    void shouldApplySocketTimeout() {
        ApiConfig timeoutConfig = ConfigFactory.create(
                ApiConfig.class,
                Map.of(
                        "api.socket-timeout", "500",
                        "api.logging.enabled", "false",
                        "api.allure.enabled", "false"
                )
        );

        server.stubFor(get(urlEqualTo("/slow"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withFixedDelay(2000)));

        assertThatThrownBy(() ->
                request(timeoutConfig).get("/slow"))
                .isInstanceOfAny(
                        SocketTimeoutException.class,
                        RuntimeException.class
                )
                .satisfies(exception -> {
                    Throwable root = exception;

                    while (root.getCause() != null
                            && root.getCause() != root) {
                        root = root.getCause();
                    }

                    org.assertj.core.api.Assertions.assertThat(root)
                            .isInstanceOf(SocketTimeoutException.class);
                });
    }

    @Test
    void shouldFollowRedirectWhenEnabled() {
        stubRedirect();

        ApiConfig redirectConfig = ConfigFactory.create(
                ApiConfig.class,
                Map.of(
                        "api.follow-redirects", "true",
                        "api.logging.enabled", "false",
                        "api.allure.enabled", "false"
                )
        );

        request(redirectConfig)
                .get("/redirect")
                .then()
                .spec(ok())
                .body(equalTo("Redirect completed"));
    }

    @Test
    void shouldNotFollowRedirectWhenDisabled() {
        stubRedirect();

        ApiConfig redirectConfig = ConfigFactory.create(
                ApiConfig.class,
                Map.of(
                        "api.follow-redirects", "false",
                        "api.logging.enabled", "false",
                        "api.allure.enabled", "false"
                )
        );

        request(redirectConfig)
                .get("/redirect")
                .then()
                .spec(status(302))
                .spec(headerEquals("Location", "/target"));
    }

    private void stubRedirect() {
        server.stubFor(get(urlEqualTo("/redirect"))
                .willReturn(aResponse()
                        .withStatus(302)
                        .withHeader("Location", "/target")));

        server.stubFor(get(urlEqualTo("/target"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "text/plain")
                        .withBody("Redirect completed")));
    }
}
