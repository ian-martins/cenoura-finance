package br.com.ian.cf;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class TransactionControllerTest {
    private static final String BASE = "/transactions";
    private static final String PURCHASE = """
            {"amount":500,"currency":"BRL","type":"EXPENSE","description":"Loja",
             "date":"2026-01-28","status":"POSTED"}
            """;

    private RequestSpecification json(String body) {
        return given().contentType("application/json").body(body);
    }

    private String create(String body) {
        return json(body).post(BASE + "/new").then().statusCode(201).extract().path("id");
    }

    @Test
    void partialRefundThenRemaining() {
        String id = create(PURCHASE);
        String path = BASE + "/" + id;
        String refund = json("""
                {"amount":200,"date":"2026-02-03"}
                """).post(path + "/refunds").then().statusCode(201)
                .body("originalTransactionId", equalTo(id), "type", equalTo("REFUND_CREDIT"))
                .extract().path("id");
        given().get(BASE + "/" + refund).then().statusCode(200)
                .body("date", equalTo("2026-02-03"), "originalTransactionId", equalTo(id));
        given().get(path).then().body("status", equalTo("PARTIALLY_REFUNDED"));
        json("""
                {"amount":301,"date":"2026-02-04"}
                """).post(path + "/refunds").then().statusCode(409);
        given().patch(path + "/refunded").then().statusCode(200).body("status", equalTo("REFUNDED"));
        given().patch(path + "/refunded").then().statusCode(409);
        given().get(BASE + "/all").then().statusCode(200)
                .body("findAll { it.originalTransactionId == '" + id + "' }.amount.collect { it.intValue() }",
                        containsInAnyOrder(200, 300));
    }

    @Test
    void batchAndTransitions() {
        String pending = PURCHASE.replace("POSTED", "PENDING");
        var ids = json("[" + pending + "," + pending + "]").post(BASE + "/news").then()
                .statusCode(201).extract().jsonPath().getList("id", String.class);
        String first = BASE + "/" + ids.get(0);
        given().patch(first + "/refunded").then().statusCode(409);
        given().patch(first + "/posted").then().statusCode(200).body("status", equalTo("POSTED"));
        given().patch(first + "/cancelled").then().statusCode(409);
        given().patch(BASE + "/" + ids.get(1) + "/cancelled").then()
                .statusCode(200).body("status", equalTo("CANCELLED"));
    }

    @Test
    void invalidRequestsAndMissingIds() {
        given().get(BASE + "/" + UUID.randomUUID()).then().statusCode(404);
        given().patch(BASE + "/" + UUID.randomUUID() + "/posted").then().statusCode(404);
        json(PURCHASE.replace("BRL", "invalid")).post(BASE + "/new").then().statusCode(400);
        json("[" + PURCHASE.replace("Loja", "Lote inválido") + ",{}]").post(BASE + "/news")
                .then().statusCode(400);
        given().get(BASE + "/all").then().body("description", not(hasItem("Lote inválido")));
    }

    private RequestSpecification edit(long version, int amount) {
        return json("""
                {"expectedVersion":%d,"amount":%d,"currency":"BRL","type":"EXPENSE",
                 "description":"Valor corrigido","date":"2026-01-28"}
                """.formatted(version, amount));
    }

    @Test
    void editsPreserveOriginalAndRejectStaleRequests() {
        String id = create(PURCHASE);
        String path = BASE + "/" + id;
        edit(1, 150).put(path).then().statusCode(200).body("id", equalTo(id), "version", equalTo(2));
        edit(1, 100).put(path).then().statusCode(409);
        edit(2, -1).put(path).then().statusCode(400);
        edit(2, 150).put(path).then().statusCode(200).body("version", equalTo(2));
        given().get(path + "/history").then().statusCode(200)
                .body("transaction.version", contains(1, 2), "transaction.description", contains("Loja", "Valor corrigido"))
                .body("transaction.amount.collect { it.intValue() }", contains(500, 150))
                .body("[0].recordedAt", notNullValue(), "[1].recordedAt", notNullValue());
        String refundId = json("""
                {"amount":50,"date":"2026-02-02"}
                """).post(path + "/refunds").then().statusCode(201).extract().path("id");
        edit(3, 160).put(path).then().statusCode(409);
        edit(1, 10).put(BASE + "/" + refundId).then().statusCode(409);
        given().get(path + "/history").then().body("[2].transaction.status", equalTo("PARTIALLY_REFUNDED"));
    }

    @Test
    void legacyTransactionStartsWithUndatedBaseline() {
        UUID id = UUID.randomUUID();
        io.quarkus.narayana.jta.QuarkusTransaction.requiringNew().run(() ->
                jakarta.enterprise.inject.spi.CDI.current().select(jakarta.persistence.EntityManager.class).get()
                        .createNativeQuery("""
                                insert into transactions (id, amount, currency, type, date, status, description)
                                values (:id, 500, 'BRL', 'EXPENSE', DATE '2026-01-28', 'PENDING', 'Legado')
                                """).setParameter("id", id).executeUpdate());
        String path = BASE + "/" + id;
        given().get(path + "/history").then().statusCode(200).body("[0].recordedAt", nullValue());
        given().patch(path + "/posted").then().statusCode(200).body("version", equalTo(2));
        edit(1, 150).put(path).then().statusCode(409);
        edit(2, 150).put(path).then().statusCode(200);
        given().get(path + "/history").then().body("transaction.version", contains(1, 2, 3),
                "[0].recordedAt", nullValue(), "[0].transaction.status", equalTo("PENDING"));
        given().get(BASE + "/" + UUID.randomUUID() + "/history").then().statusCode(404);
    }

    @Test
    void twoEditorsCannotOverwriteTheSameVersion() {
        String path = BASE + "/" + create(PURCHASE);
        var first = java.util.concurrent.CompletableFuture.supplyAsync(() -> edit(1, 110).put(path).statusCode());
        var second = java.util.concurrent.CompletableFuture.supplyAsync(() -> edit(1, 120).put(path).statusCode());
        org.hamcrest.MatcherAssert.assertThat(java.util.List.of(first.join(), second.join()), containsInAnyOrder(200, 409));
        given().get(path + "/history").then().body("transaction.version", contains(1, 2));
    }
}
