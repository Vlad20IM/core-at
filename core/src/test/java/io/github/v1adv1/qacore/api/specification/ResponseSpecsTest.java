package io.github.v1adv1.qacore.api.specification;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder;
import io.github.v1adv1.qacore.api.config.ApiConfig;
import io.restassured.response.Response;
import io.restassured.specification.ResponseSpecification;
import org.aeonbits.owner.ConfigFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Map;
import java.util.stream.Stream;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static io.github.v1adv1.qacore.api.specification.ResponseSpecs.*;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.*;

class ResponseSpecsTest {

    private WireMockServer server;

    private final ApiConfig config = ConfigFactory.create(
            ApiConfig.class,
            Map.of(
                    "api.logging.enabled", "false",
                    "api.allure.enabled", "false"
            )
    );

    @BeforeEach
    void startServer() {
        server = new WireMockServer(options().dynamicPort());
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop();
    }

    private Response request() {
        return given()
                .spec(RequestSpecFactory.create(config))
                .baseUri(server.baseUrl())
                .get("/test");
    }

    private Response respondWith(int code) {
        server.stubFor(get(urlEqualTo("/test")).willReturn(aResponse().withStatus(code)));

        return request();
    }

    private Response respondWithJson(int code, String body) {
        server.stubFor(get(urlEqualTo("/test"))
                .willReturn(aResponse()
                        .withStatus(code)
                        .withHeader(
                                "Content-Type",
                                "application/json"
                        )
                        .withBody(body)));

        return request();
    }

    static Stream<Arguments> statusCases() {
        return Stream.of(
                Arguments.of(200, ok()),
                Arguments.of(201, created()),
                Arguments.of(202, accepted()),
                Arguments.of(204, noContent()),
                Arguments.of(400, badRequest()),
                Arguments.of(401, unauthorized()),
                Arguments.of(403, forbidden()),
                Arguments.of(404, notFound()),
                Arguments.of(405, methodNotAllowed()),
                Arguments.of(406, notAcceptable()),
                Arguments.of(409, conflict()),
                Arguments.of(412, preconditionFailed()),
                Arguments.of(413, contentTooLarge()),
                Arguments.of(415, unsupportedMediaType()),
                Arguments.of(422, unprocessableContent()),
                Arguments.of(429, tooManyRequests()),
                Arguments.of(500, internalServerError()),
                Arguments.of(502, badGateway()),
                Arguments.of(503, serviceUnavailable()),
                Arguments.of(504, gatewayTimeout())
        );
    }

    @ParameterizedTest(name = "Статус {0}")
    @MethodSource("statusCases")
    void shouldValidateStatusCode(int code, ResponseSpecification spec) {
        respondWith(code).then().spec(spec);
    }

    @ParameterizedTest(name = "Отклонение неверного статуса для {0}")
    @MethodSource("statusCases")
    void shouldRejectIncorrectStatusCode(int code, ResponseSpecification spec) {
        int incorrectCode = code == 200 ? 400 : 200;

        Response response = respondWith(incorrectCode);

        assertThatThrownBy(() -> response.then().spec(spec))
                .isInstanceOf(AssertionError.class);
    }

    @Test
    void shouldValidateCustomStatusCode() {
        respondWith(418).then().spec(status(418));
    }

    @Test
    void shouldValidateOkJson() {
        respondWithJson(200, "{\"id\":1}")
                .then()
                .spec(okJson());
    }

    @Test
    void shouldValidateCreatedJson() {
        respondWithJson(201, "{\"id\":1}")
                .then()
                .spec(createdJson());
    }

    @Test
    void shouldRejectIncorrectStatusInOkJson() {
        Response response = respondWithJson(201, "{\"id\":1}");

        assertThatThrownBy(() -> response.then().spec(okJson()))
                .isInstanceOf(AssertionError.class);
    }

    @Test
    void shouldRejectIncorrectStatusInCreatedJson() {
        Response response = respondWithJson(200, "{\"id\":1}");

        assertThatThrownBy(() -> response.then().spec(createdJson()))
                .isInstanceOf(AssertionError.class);
    }

    @Test
    void shouldRejectEmptyBodyInOkJson() {
        Response response = respondWithJson(200, "");

        assertThatThrownBy(() -> response.then().spec(okJson()))
                .isInstanceOf(AssertionError.class);
    }

    @Test
    void shouldRejectEmptyBodyInCreatedJson() {
        Response response = respondWithJson(201, "");

        assertThatThrownBy(() -> response.then().spec(createdJson()))
                .isInstanceOf(AssertionError.class);
    }

    @Test
    void shouldValidateJsonContentType() {
        respondWithJson(200, "{}")
                .then()
                .spec(json());
    }

    @Test
    void shouldRejectIncorrectJsonContentType() {
        server.stubFor(get(urlEqualTo("/test"))
                .willReturn(okResponse()
                        .withHeader("Content-Type", "text/plain")
                        .withBody("text")));

        Response response = request();

        assertThatThrownBy(() -> response.then().spec(json()))
                .isInstanceOf(AssertionError.class);
    }

    @Test
    void shouldValidateXmlContentType() {
        server.stubFor(get(urlEqualTo("/test"))
                .willReturn(okResponse()
                        .withHeader(
                                "Content-Type",
                                "application/xml"
                        )
                        .withBody("<risk/>")));

        request().then().spec(xml());
    }

    @Test
    void shouldRejectIncorrectXmlContentType() {
        Response response = respondWithJson(200, "{}");

        assertThatThrownBy(() -> response.then().spec(xml()))
                .isInstanceOf(AssertionError.class);
    }

    @Test
    void shouldValidateEmptyBody() {
        respondWith(200).then().spec(emptyBody());
    }

    @Test
    void shouldRejectNonEmptyBody() {
        Response response = respondWithJson(200, "{}");

        assertThatThrownBy(() -> response.then().spec(emptyBody()))
                .isInstanceOf(AssertionError.class);
    }

    @Test
    void shouldValidateNotEmptyBody() {
        respondWithJson(200, "{}")
                .then()
                .spec(notEmptyBody());
    }

    @Test
    void shouldRejectEmptyBody() {
        Response response = respondWith(200);

        assertThatThrownBy(() -> response.then().spec(notEmptyBody()))
                .isInstanceOf(AssertionError.class);
    }

    @Test
    void shouldValidateHeaderPresence() {
        server.stubFor(get(urlEqualTo("/test"))
                .willReturn(okResponse()
                        .withHeader("X-Request-ID", "123")));

        request()
                .then()
                .spec(headerExists("X-Request-ID"));
    }

    @Test
    void shouldRejectMissingHeader() {
        Response response = respondWith(200);

        assertThatThrownBy(() -> response.then()
                .spec(headerExists("X-Request-ID")))
                .isInstanceOf(AssertionError.class);
    }

    @Test
    void shouldValidateHeaderValue() {
        server.stubFor(get(urlEqualTo("/test"))
                .willReturn(okResponse()
                        .withHeader("X-Request-ID", "123")));

        request()
                .then()
                .spec(headerEquals("X-Request-ID", "123"));
    }

    @Test
    void shouldRejectIncorrectHeaderValue() {
        server.stubFor(get(urlEqualTo("/test"))
                .willReturn(okResponse()
                        .withHeader("X-Request-ID", "123")));

        Response response = request();

        assertThatThrownBy(() -> response.then()
                .spec(headerEquals("X-Request-ID", "456")))
                .isInstanceOf(AssertionError.class);
    }

    @Test
    void shouldValidateJsonSchema() {
        respondWithJson(200, "{\"id\":1}")
                .then()
                .spec(jsonSchema("schemas/test-response.json"));
    }

    @Test
    void shouldRejectInvalidJsonSchema() {
        Response response = respondWithJson(
                200,
                "{\"id\":\"invalid\"}"
        );

        assertThatThrownBy(() -> response.then()
                .spec(jsonSchema("schemas/test-response.json")))
                .isInstanceOf(AssertionError.class);
    }

    @Test
    void shouldValidateResponseTime() {
        respondWith(200)
                .then()
                .spec(responseTimeLessThan(10000));
    }

    @Test
    void shouldRejectExceededResponseTime() {
        server.stubFor(get(urlEqualTo("/test"))
                .willReturn(okResponse()
                        .withFixedDelay(200)));

        Response response = request();

        assertThatThrownBy(() -> response.then()
                .spec(responseTimeLessThan(100)))
                .isInstanceOf(AssertionError.class);
    }

    @Test
    void shouldCombineSpecifications() {
        server.stubFor(get(urlEqualTo("/test"))
                .willReturn(okResponse()
                        .withHeader(
                                "Content-Type",
                                "application/json"
                        )
                        .withHeader("X-Request-ID", "123")
                        .withBody("{\"id\":1}")));

        request()
                .then()
                .spec(okJson())
                .spec(headerExists("X-Request-ID"))
                .spec(jsonSchema("schemas/test-response.json"));
    }

    @Test
    void shouldCreateIndependentSpecifications() {
        assertThat(ok()).isNotSameAs(ok());
    }

    private static ResponseDefinitionBuilder okResponse() {
        return aResponse().withStatus(200);
    }
}