package io.github.susimsek.springbootmonitoring.gatling;

import static io.gatling.javaapi.core.CoreDsl.StringBody;
import static io.gatling.javaapi.core.CoreDsl.constantConcurrentUsers;
import static io.gatling.javaapi.core.CoreDsl.details;
import static io.gatling.javaapi.core.CoreDsl.exec;
import static io.gatling.javaapi.core.CoreDsl.global;
import static io.gatling.javaapi.core.CoreDsl.jsonPath;
import static io.gatling.javaapi.core.CoreDsl.rampConcurrentUsers;
import static io.gatling.javaapi.core.CoreDsl.scenario;
import static io.gatling.javaapi.http.HttpDsl.http;
import static io.gatling.javaapi.http.HttpDsl.status;

import io.gatling.javaapi.core.ChainBuilder;
import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;
import java.util.UUID;

public class ObservabilitySimulation extends Simulation {

    private final HttpProtocolBuilder httpProtocol = GatlingDefaults.httpProtocol();

    private final ChainBuilder readFlow =
            exec(http("Readiness")
                            .get("/actuator/health/readiness")
                            .check(status().is(200), jsonPath("$.status").is("UP")))
                    .exec(
                            http("Caffeine cache lookup")
                                    .get("/api/v1/demo/cache/gatling-load-test")
                                    .check(
                                            status().is(200),
                                            jsonPath("$.key").is("gatling-load-test")))
                    .exec(http("List orders").get("/api/v1/orders").check(status().is(200)))
                    .exec(
                            http("Timed application work")
                                    .get("/api/v1/demo/work?delayMs=10")
                                    .check(status().is(200), jsonPath("$.status").is("completed")))
                    .pause(GatlingDefaults.pause());

    private final ChainBuilder orderFlow =
            exec(session -> session.set("sku", "gatling-" + UUID.randomUUID()))
                    .exec(
                            http("Create order")
                                    .post("/api/v1/orders")
                                    .body(
                                            StringBody(
                                                    "{\"sku\":\"#{sku}\",\"quantity\":1,"
                                                            + "\"unitPrice\":12.50}"))
                                    .asJson()
                                    .check(status().is(201), jsonPath("$.id").saveAs("orderId")))
                    .exitHereIfFailed()
                    .exec(
                            http("Publish order event")
                                    .post("/api/v1/orders/#{orderId}/publish")
                                    .check(status().is(202)))
                    .pause(GatlingDefaults.pause());

    private final ScenarioBuilder readScenario =
            scenario("Read, cache and timed work").exec(readFlow);

    private final ScenarioBuilder orderScenario =
            scenario("Create order and publish Kafka event").exec(orderFlow);

    {
        setUp(
                        readScenario.injectClosed(
                                rampConcurrentUsers(0)
                                        .to(GatlingDefaults.readUsers())
                                        .during(GatlingDefaults.rampDuration()),
                                constantConcurrentUsers(GatlingDefaults.readUsers())
                                        .during(GatlingDefaults.testDuration())),
                        orderScenario.injectClosed(
                                rampConcurrentUsers(0)
                                        .to(GatlingDefaults.writeUsers())
                                        .during(GatlingDefaults.rampDuration()),
                                constantConcurrentUsers(GatlingDefaults.writeUsers())
                                        .during(GatlingDefaults.testDuration())))
                .protocols(httpProtocol)
                .assertions(
                        global().failedRequests()
                                .percent()
                                .lte(GatlingDefaults.maxFailurePercentage()),
                        global().responseTime()
                                .percentile3()
                                .lte(GatlingDefaults.maxP95ResponseTimeMillis()),
                        global().responseTime()
                                .percentile4()
                                .lte(GatlingDefaults.maxP99ResponseTimeMillis()),
                        details("Readiness")
                                .responseTime()
                                .percentile3()
                                .lte(GatlingDefaults.maxP95ResponseTimeMillis()),
                        details("Create order")
                                .responseTime()
                                .percentile3()
                                .lte(GatlingDefaults.maxP95ResponseTimeMillis()),
                        details("Publish order event")
                                .responseTime()
                                .percentile3()
                                .lte(GatlingDefaults.maxP95ResponseTimeMillis()))
                .maxDuration(GatlingDefaults.maxDuration());
    }
}
