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
}
