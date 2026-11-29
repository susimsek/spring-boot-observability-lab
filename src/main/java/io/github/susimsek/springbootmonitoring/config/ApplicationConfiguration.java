package io.github.susimsek.springbootmonitoring.config;

import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Configuration;

/** Scans typed application settings in the configuration package. */
@Configuration(proxyBeanMethods = false)
@ConfigurationPropertiesScan
public class ApplicationConfiguration {}
