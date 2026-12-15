package io.github.v1adv1.qacore.api.integration;

import com.github.tomakehurst.wiremock.WireMockServer;
import io.github.v1adv1.qacore.api.config.ApiConfig;
import io.github.v1adv1.qacore.api.specification.RequestSpecFactory;
import io.restassured.specification.RequestSpecification;
import org.aeonbits.owner.ConfigFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

import java.util.Map;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.absent;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static io.github.v1adv1.qacore.api.specification.ResponseSpecs.ok;
import static io.github.v1adv1.qacore.api.specification.ResponseSpecs.okJson;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

/** Проверки независимости HTTP-запросов при многопоточности. */
@Execution(ExecutionMode.CONCURRENT)
@TestInstance(TestInstance.Lifecycle.PER_METHOD)
class ApiParallelIntegrationTest {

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

    private RequestSpecification request(String baseUrl) {
        return given()
                .spec(RequestSpecFactory.create(config))
                .baseUri(baseUrl);
    }

    @RepeatedTest(20)
    void shouldExecuteIndependentParallelRequests(
            RepetitionInfo repetitionInfo) {

        int id = repetitionInfo.getCurrentRepetition();

        String token = "token-" + id;
        String header = "header-" + id;
        String cookie = "cookie-" + id;

        server.stubFor(get(urlPathEqualTo("/resources"))
                .withHeader(
                        "Authorization",
                        com.github.tomakehurst.wiremock.client.WireMock
                                .equalTo("Bearer " + token))
                .withHeader(
                        "X-Request-Id",
                        com.github.tomakehurst.wiremock.client.WireMock
                                .equalTo(header))
                .withQueryParam(
                        "id",
                        com.github.tomakehurst.wiremock.client.WireMock
                                .equalTo(String.valueOf(id)))
                .withCookie(
                        "session",
                        com.github.tomakehurst.wiremock.client.WireMock
                                .equalTo(cookie))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withFixedDelay(100)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {"id": %d}
                                """.formatted(id))));

        request(server.baseUrl())
                .auth().oauth2(token)
                .header("X-Request-Id", header)
                .queryParam("id", id)
                .cookie("session", cookie)
                .get("/resources")
                .then()
                .spec(okJson())
                .body("id", equalTo(id));
    }

    @Test
    void shouldNotLeakDataBetweenRequests() {
        server.stubFor(get(urlPathEqualTo("/first"))
                .withHeader(
                        "Authorization",
                        com.github.tomakehurst.wiremock.client.WireMock
                                .equalTo("Bearer first-token"))
                .withHeader(
                        "X-Request-Id",
                        com.github.tomakehurst.wiremock.client.WireMock
                                .equalTo("first-header"))
                .withQueryParam(
                        "id",
                        com.github.tomakehurst.wiremock.client.WireMock
                                .equalTo("1"))
                .withCookie(
                        "session",
                        com.github.tomakehurst.wiremock.client.WireMock
                                .equalTo("first-cookie"))
                .willReturn(aResponse().withStatus(200)));

        server.stubFor(get(urlPathEqualTo("/second"))
                .withHeader("Authorization", absent())
                .withHeader("X-Request-Id", absent())
                .withHeader("Cookie", absent())
                .withQueryParam("id", absent())
                .willReturn(aResponse().withStatus(200)));

        request(server.baseUrl())
                .auth().oauth2("first-token")
                .header("X-Request-Id", "first-header")
                .queryParam("id", 1)
                .cookie("session", "first-cookie")
                .get("/first")
                .then()
                .spec(ok());

        request(server.baseUrl())
                .get("/second")
                .then()
                .spec(ok());
    }

    @Test
    void shouldExecuteRequestsToDifferentServices() {
        WireMockServer secondServer =
                new WireMockServer(options().dynamicPort());

        try {
            secondServer.start();

            server.stubFor(get(urlEqualTo("/resource"))
                    .withHeader(
                            "Authorization",
                            com.github.tomakehurst.wiremock.client.WireMock
                                    .equalTo("Bearer first-token"))
                    .willReturn(aResponse()
                            .withStatus(200)
                            .withHeader("Content-Type", "application/json")
                            .withBody("""
                                    {"service": "first"}
                                    """)));

            secondServer.stubFor(get(urlEqualTo("/resource"))
                    .withHeader(
                            "Authorization",
                            com.github.tomakehurst.wiremock.client.WireMock
                                    .equalTo("Bearer second-token"))
                    .willReturn(aResponse()
                            .withStatus(200)
                            .withHeader("Content-Type", "application/json")
                            .withBody("""
                                    {"service": "second"}
                                    """)));

            request(server.baseUrl())
                    .auth().oauth2("first-token")
                    .get("/resource")
                    .then()
                    .spec(okJson())
                    .body("service", equalTo("first"));

            request(secondServer.baseUrl())
                    .auth().oauth2("second-token")
                    .get("/resource")
                    .then()
                    .spec(okJson())
                    .body("service", equalTo("second"));

        } finally {
            secondServer.stop();
        }
    }
}
