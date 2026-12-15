package io.github.v1adv1.qacore.api.integration;

import com.github.tomakehurst.wiremock.WireMockServer;
import io.github.v1adv1.qacore.api.config.ApiConfig;
import io.github.v1adv1.qacore.api.specification.RequestSpecFactory;
import io.qameta.allure.Allure;
import io.qameta.allure.model.Attachment;
import org.aeonbits.owner.ConfigFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static io.github.v1adv1.qacore.api.specification.ResponseSpecs.okJson;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

/** Интеграционные проверки логирования и Allure. */
@Isolated
class ApiReportingIntegrationTest {

    private WireMockServer server;

    @BeforeEach
    void setUp() {
        server = new WireMockServer(options().dynamicPort());
        server.start();

        server.stubFor(get(urlEqualTo("/reporting"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {"message": "unique-response-marker"}
                                """)));
    }

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop();
        }
    }

    private ApiConfig config(boolean logging, boolean allure) {
        return ConfigFactory.create(
                ApiConfig.class,
                Map.of(
                        "api.logging.enabled", String.valueOf(logging),
                        "api.allure.enabled", String.valueOf(allure)
                )
        );
    }

    private void executeRequest(ApiConfig config) {
        given()
                .spec(RequestSpecFactory.create(config))
                .baseUri(server.baseUrl())
                .header("X-Test-Header", "unique-request-marker")
                .get("/reporting")
                .then()
                .spec(okJson());
    }

    private String captureOutput(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try (PrintStream captured = new PrintStream(
                output, true, StandardCharsets.UTF_8)) {

            System.setOut(captured);

            try {
                action.run();
            } finally {
                System.setOut(original);
            }
        }

        return output.toString(StandardCharsets.UTF_8);
    }

    private List<Attachment> currentAttachments() {
        String uuid = Allure.getLifecycle()
                .getCurrentTestCase()
                .orElseThrow(() -> new IllegalStateException(
                        "Текущий Allure TestResult отсутствует"
                ));

        List<Attachment> attachments = new ArrayList<>();

        Allure.getLifecycle().updateTestCase(uuid, result ->
                attachments.addAll(result.getAttachments()));

        return attachments;
    }

    @Test
    void shouldLogRequestAndResponseWhenEnabled() {
        String output = captureOutput(() ->
                executeRequest(config(true, false)));

        assertThat(output)
                .contains("unique-request-marker")
                .contains("unique-response-marker")
                .contains("/reporting");
    }

    @Test
    void shouldNotLogRequestAndResponseWhenDisabled() {
        String output = captureOutput(() ->
                executeRequest(config(false, false)));

        assertThat(output)
                .doesNotContain("unique-request-marker")
                .doesNotContain("unique-response-marker");
    }

    @Test
    void shouldAttachRequestAndResponseWhenAllureEnabled() {
        int before = currentAttachments().size();

        executeRequest(config(false, true));

        List<Attachment> attachments = currentAttachments();

        assertThat(attachments).hasSize(before + 2);

        assertThat(attachments.subList(before, attachments.size()))
                .allSatisfy(attachment -> {
                    assertThat(attachment.getName()).isNotBlank();
                    assertThat(attachment.getSource()).isNotBlank();
                    assertThat(attachment.getType()).isEqualTo("text/html");
                });
    }

    @Test
    void shouldNotAttachRequestAndResponseWhenAllureDisabled() {
        int before = currentAttachments().size();

        executeRequest(config(false, false));

        assertThat(currentAttachments()).hasSize(before);
    }

    @Test
    void shouldAttachRequestAndResponseWithoutLogging() {
        int before = currentAttachments().size();

        String output = captureOutput(() ->
                executeRequest(config(false, true)));

        assertThat(currentAttachments()).hasSize(before + 2);

        assertThat(output)
                .doesNotContain("unique-request-marker")
                .doesNotContain("unique-response-marker");
    }

    @Test
    void shouldLogRequestAndResponseWithoutAllure() {
        int before = currentAttachments().size();

        String output = captureOutput(() ->
                executeRequest(config(true, false)));

        assertThat(currentAttachments()).hasSize(before);

        assertThat(output)
                .contains("unique-request-marker")
                .contains("unique-response-marker");
    }
}
