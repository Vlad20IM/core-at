package io.github.v1adv1.qacore.api.specification;

import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.ResponseSpecification;

import static io.restassured.module.jsv.JsonSchemaValidator
        .matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;

/** Стандартные спецификации HTTP-ответов. */
public final class ResponseSpecs {

    private ResponseSpecs() {}

    // ==================== 2xx ====================

    /** Проверяет статус 200 OK. */
    public static ResponseSpecification ok() {
        return status(200);
    }

    /** Проверяет статус 200 и непустое JSON-тело. */
    public static ResponseSpecification okJson() {
        return new ResponseSpecBuilder()
                .expectStatusCode(200)
                .expectContentType(ContentType.JSON)
                .expectBody(not(isEmptyOrNullString()))
                .build();
    }

    /** Проверяет статус 201 Created. */
    public static ResponseSpecification created() {
        return status(201);
    }

    /** Проверяет статус 201 и непустое JSON-тело. */
    public static ResponseSpecification createdJson() {
        return new ResponseSpecBuilder()
                .expectStatusCode(201)
                .expectContentType(ContentType.JSON)
                .expectBody(not(isEmptyOrNullString()))
                .build();
    }

    /** Проверяет статус 202 Accepted. */
    public static ResponseSpecification accepted() {
        return status(202);
    }

    /** Проверяет статус 204 и отсутствие тела ответа. */
    public static ResponseSpecification noContent() {
        return new ResponseSpecBuilder()
                .expectStatusCode(204)
                .expectBody(isEmptyString())
                .build();
    }

    // ==================== 4xx ====================

    /** Проверяет статус 400 Bad Request. */
    public static ResponseSpecification badRequest() {
        return status(400);
    }

    /** Проверяет статус 401 Unauthorized. */
    public static ResponseSpecification unauthorized() {
        return status(401);
    }

    /** Проверяет статус 403 Forbidden. */
    public static ResponseSpecification forbidden() {
        return status(403);
    }

    /** Проверяет статус 404 Not Found. */
    public static ResponseSpecification notFound() {
        return status(404);
    }

    /** Проверяет статус 405 Method Not Allowed. */
    public static ResponseSpecification methodNotAllowed() {
        return status(405);
    }

    /** Проверяет статус 406 Not Acceptable. */
    public static ResponseSpecification notAcceptable() {
        return status(406);
    }

    /** Проверяет статус 409 Conflict. */
    public static ResponseSpecification conflict() {
        return status(409);
    }

    /** Проверяет статус 412 Precondition Failed. */
    public static ResponseSpecification preconditionFailed() {
        return status(412);
    }

    /** Проверяет статус 413 Content Too Large. */
    public static ResponseSpecification contentTooLarge() {
        return status(413);
    }

    /** Проверяет статус 415 Unsupported Media Type. */
    public static ResponseSpecification unsupportedMediaType() {
        return status(415);
    }

    /** Проверяет статус 422 Unprocessable Content. */
    public static ResponseSpecification unprocessableContent() {
        return status(422);
    }

    /** Проверяет статус 429 Too Many Requests. */
    public static ResponseSpecification tooManyRequests() {
        return status(429);
    }

    // ==================== 5xx ====================

    /** Проверяет статус 500 Internal Server Error. */
    public static ResponseSpecification internalServerError() {
        return status(500);
    }

    /** Проверяет статус 502 Bad Gateway. */
    public static ResponseSpecification badGateway() {
        return status(502);
    }

    /** Проверяет статус 503 Service Unavailable. */
    public static ResponseSpecification serviceUnavailable() {
        return status(503);
    }

    /** Проверяет статус 504 Gateway Timeout. */
    public static ResponseSpecification gatewayTimeout() {
        return status(504);
    }

    // ==================== STATUS ====================

    /** Проверяет указанный статус-код. */
    public static ResponseSpecification status(int code) {
        return new ResponseSpecBuilder()
                .expectStatusCode(code)
                .build();
    }

    // ==================== CONTENT TYPE ====================

    /** Проверяет Content-Type JSON. */
    public static ResponseSpecification json() {
        return new ResponseSpecBuilder()
                .expectContentType(ContentType.JSON)
                .build();
    }

    /** Проверяет Content-Type XML. */
    public static ResponseSpecification xml() {
        return new ResponseSpecBuilder()
                .expectContentType(ContentType.XML)
                .build();
    }

    // ==================== BODY ====================

    /** Проверяет отсутствие тела ответа. */
    public static ResponseSpecification emptyBody() {
        return new ResponseSpecBuilder()
                .expectBody(isEmptyString())
                .build();
    }

    /** Проверяет наличие непустого тела ответа. */
    public static ResponseSpecification notEmptyBody() {
        return new ResponseSpecBuilder()
                .expectBody(not(isEmptyOrNullString()))
                .build();
    }

    // ==================== HEADERS ====================

    /** Проверяет наличие указанного заголовка. */
    public static ResponseSpecification headerExists(String name) {
        return new ResponseSpecBuilder()
                .expectHeader(name, notNullValue(String.class))
                .build();
    }

    /** Проверяет значение указанного заголовка. */
    public static ResponseSpecification headerEquals(String name, String value) {
        return new ResponseSpecBuilder()
                .expectHeader(name, equalTo(value))
                .build();
    }

    // ==================== JSON SCHEMA ====================

    /** Проверяет соответствие JSON-схеме из classpath. */
    public static ResponseSpecification jsonSchema(String path) {
        return new ResponseSpecBuilder()
                .expectBody(matchesJsonSchemaInClasspath(path))
                .build();
    }

    // ==================== RESPONSE TIME ====================

    /** Проверяет время ответа в миллисекундах. */
    public static ResponseSpecification responseTimeLessThan(long millis) {
        return new ResponseSpecBuilder()
                .expectResponseTime(lessThan(millis))
                .build();
    }
}