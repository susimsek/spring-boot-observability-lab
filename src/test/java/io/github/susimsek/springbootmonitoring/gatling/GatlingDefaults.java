package io.github.susimsek.springbootmonitoring.gatling;

import static io.gatling.javaapi.http.HttpDsl.http;

import io.gatling.javaapi.http.HttpProtocolBuilder;
import java.time.Duration;
import java.util.Optional;

public final class GatlingDefaults {

    private GatlingDefaults() {}

    public static String host() {
        return Optional.ofNullable(System.getProperty("httpHost")).orElse("127.0.0.1");
    }

    public static int port() {
        return Integer.getInteger("httpPort", 8080);
    }

    public static String baseUrl() {
        return Optional.ofNullable(System.getProperty("httpBaseUrl"))
                .orElseGet(() -> "http://" + host() + ":" + port());
    }

    public static int users() {
        return Integer.getInteger("users", 5);
    }

    public static int writeUsers() {
        return Integer.getInteger("writeUsers", 1);
    }

    public static int readUsers() {
        return Integer.getInteger("readUsers", Math.max(users() - writeUsers(), 1));
    }

    public static Duration rampDuration() {
        return Duration.ofSeconds(Integer.getInteger("rampSeconds", 10));
    }

    public static Duration testDuration() {
        return Duration.ofSeconds(Integer.getInteger("durationSeconds", 30));
    }

    public static Duration maxDuration() {
        return rampDuration().plus(testDuration()).plusSeconds(30);
    }

    public static Duration pause() {
        return Duration.ofMillis(Long.getLong("pauseMillis", 250L));
    }

    public static double maxFailurePercentage() {
        return Double.parseDouble(System.getProperty("maxFailurePercentage", "1.0"));
    }

    public static int maxP95ResponseTimeMillis() {
        return Integer.getInteger("maxP95ResponseTimeMillis", 2_000);
    }

    public static int maxP99ResponseTimeMillis() {
        return Integer.getInteger("maxP99ResponseTimeMillis", 3_000);
    }

    public static HttpProtocolBuilder httpProtocol() {
        return http.baseUrl(baseUrl())
                .acceptHeader("application/json")
                .contentTypeHeader("application/json")
                .userAgentHeader("Gatling Observability Load Test");
    }
}
