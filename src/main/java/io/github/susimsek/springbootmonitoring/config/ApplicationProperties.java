package io.github.susimsek.springbootmonitoring.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.ConstructorBinding;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "app")
public record ApplicationProperties(
        @DefaultValue Cache cache,
        @DefaultValue OpenApi openApi,
        @DefaultValue Kafka kafka) {

    @ConstructorBinding
    public ApplicationProperties {
        cache = cache == null ? new Cache() : cache;
        openApi = openApi == null ? new OpenApi() : openApi;
        kafka = kafka == null ? new Kafka("orders.created") : kafka;
    }

    public ApplicationProperties() {
        this(new Cache(), new OpenApi(), new Kafka("orders.created"));
    }

    public ApplicationProperties(Cache cache) {
        this(cache, new OpenApi(), new Kafka("orders.created"));
    }

    public record Cache(@DefaultValue Caffeine caffeine) {

        @ConstructorBinding
        public Cache {
            caffeine = caffeine == null ? new Caffeine() : caffeine;
        }

        public Cache() {
            this(new Caffeine());
        }
    }

    public record Caffeine(
            @DefaultValue("PT10M") Duration ttl, @DefaultValue("10000") long maximumSize) {

        @ConstructorBinding
        public Caffeine {
            ttl = ttl == null ? Duration.ofMinutes(10) : ttl;
        }

        public Caffeine() {
            this(Duration.ofMinutes(10), 10000);
        }
    }

    public record OpenApi(
            @DefaultValue("Spring Boot Observability Lab API") String title,
            @DefaultValue("v1") String version,
            @DefaultValue(
                            "Metrics, traces, logs, persistence, in-memory Caffeine cache, Redis"
                                    + " and Kafka demonstrations.")
                    String description,
            @DefaultValue("Apache-2.0") String license) {

        @ConstructorBinding
        public OpenApi {}

        public OpenApi() {
            this(
                    "Spring Boot Observability Lab API",
                    "v1",
                    "Metrics, traces, logs, persistence, in-memory Caffeine cache, Redis and Kafka"
                            + " demonstrations.",
                    "Apache-2.0");
        }
    }

    public record Kafka(@DefaultValue("orders.created") String orderTopic) {

        @ConstructorBinding
        public Kafka {}

        public Kafka() {
            this("orders.created");
        }
    }
}
