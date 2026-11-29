package io.github.susimsek.springbootmonitoring.config.dev;

import java.lang.reflect.InvocationTargetException;
import java.util.List;
import org.springframework.boot.data.redis.autoconfigure.DataRedisConnectionDetails;
import org.springframework.boot.data.redis.autoconfigure.DataRedisProperties;
import org.springframework.boot.kafka.autoconfigure.KafkaConnectionDetails;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/** Lets Spring manage the start and stop lifecycle of the embedded dev dependencies. */
@Configuration(proxyBeanMethods = false)
@Profile("dev")
public class EmbeddedDevServicesConfiguration {

    @Bean(initMethod = "start", destroyMethod = "stop")
    EmbeddedDevServices embeddedDevServices(DataRedisProperties redisProperties) {
        return new EmbeddedDevServices(redisProperties);
    }

    @Bean
    DataRedisConnectionDetails dataRedisConnectionDetails(EmbeddedDevServices embeddedDevServices) {
        return new DataRedisConnectionDetails() {
            @Override
            public Standalone getStandalone() {
                return embeddedDevServices.redisStandalone();
            }
        };
    }

    @Bean
    KafkaConnectionDetails kafkaConnectionDetails(EmbeddedDevServices embeddedDevServices) {
        return embeddedDevServices::kafkaBootstrapServers;
    }

    public static class EmbeddedDevServices {

        private static final String REDIS_SERVER_CLASS = "redis.embedded.RedisServer";
        private static final String KAFKA_BROKER_CLASS =
                "org.springframework.kafka.test.EmbeddedKafkaKraftBroker";

        private final DataRedisProperties redisProperties;
        private Object redis;
        private Object kafka;
        private List<String> kafkaBootstrapServers = List.of();

        EmbeddedDevServices(DataRedisProperties redisProperties) {
            this.redisProperties = redisProperties;
        }

        public void start() {
            try {
                startRedis();
                startKafka();
            } catch (ReflectiveOperationException exception) {
                stop();
                throw new IllegalStateException(
                        "Could not start embedded dev Redis/Kafka services.", unwrap(exception));
            }
        }

        public void stop() {
            stopQuietly(kafka);
            stopQuietly(redis);
            kafka = null;
            redis = null;
            kafkaBootstrapServers = List.of();
        }

        DataRedisConnectionDetails.Standalone redisStandalone() {
            return DataRedisConnectionDetails.Standalone.of(
                    redisProperties.getHost(),
                    redisProperties.getPort(),
                    redisProperties.getDatabase());
        }

        List<String> kafkaBootstrapServers() {
            return kafkaBootstrapServers;
        }

        private void startRedis() throws ReflectiveOperationException {
            Class<?> redisType = Class.forName(REDIS_SERVER_CLASS);
            redis = redisType.getConstructor(int.class).newInstance(redisProperties.getPort());
            redisType.getMethod("start").invoke(redis);
        }

        private void startKafka() throws ReflectiveOperationException {
            Class<?> kafkaType = Class.forName(KAFKA_BROKER_CLASS);
            kafka =
                    kafkaType
                            .getConstructor(int.class, int.class, String[].class)
                            .newInstance(1, 1, new String[] {"orders.created"});
            kafkaType
                    .getMethod("brokerListProperty", String.class)
                    .invoke(kafka, "spring.embedded.kafka.brokers");
            setKafkaBrokerProperty(kafka, kafkaType, "offsets.topic.replication.factor", (short) 1);
            setKafkaBrokerProperty(
                    kafka, kafkaType, "transaction.state.log.replication.factor", (short) 1);
            setKafkaBrokerProperty(kafka, kafkaType, "transaction.state.log.min.isr", 1);
            kafkaType.getMethod("afterPropertiesSet").invoke(kafka);
            String brokers = (String) kafkaType.getMethod("getBrokersAsString").invoke(kafka);
            kafkaBootstrapServers = List.of(brokers);
        }

        private static void setKafkaBrokerProperty(
                Object broker, Class<?> kafkaType, String key, Object value)
                throws ReflectiveOperationException {
            kafkaType
                    .getMethod("brokerProperty", String.class, Object.class)
                    .invoke(broker, key, value);
        }

        private static void stopQuietly(Object service) {
            if (service == null) {
                return;
            }
            try {
                String method =
                        service.getClass().getName().equals(KAFKA_BROKER_CLASS)
                                ? "destroy"
                                : "stop";
                service.getClass().getMethod(method).invoke(service);
            } catch (ReflectiveOperationException ignored) {
                // Continue stopping the remaining local services if one is already stopped.
            }
        }

        private static Throwable unwrap(ReflectiveOperationException exception) {
            if (exception instanceof InvocationTargetException invocation
                    && invocation.getTargetException() != null) {
                return invocation.getTargetException();
            }
            return exception;
        }
    }
}
