package io.github.susimsek.springbootmonitoring.config.observability;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.instrumentation.jdbc.datasource.JdbcTelemetry;
import io.opentelemetry.instrumentation.jdbc.datasource.OpenTelemetryDataSource;
import javax.sql.DataSource;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Adds OpenTelemetry JDBC spans while leaving the configured connection pool underneath. */
@Configuration(proxyBeanMethods = false)
public class JdbcTracingConfiguration {

    @Bean
    static BeanPostProcessor jdbcTracingDataSourcePostProcessor(
            ObjectProvider<OpenTelemetry> openTelemetryProvider) {
        return new BeanPostProcessor() {
            @Override
            public Object postProcessAfterInitialization(Object bean, String beanName) {
                if (bean instanceof DataSource dataSource
                        && !(bean instanceof OpenTelemetryDataSource)) {
                    return JdbcTelemetry.create(openTelemetryProvider.getObject()).wrap(dataSource);
                }
                return bean;
            }
        };
    }
}
