package io.github.susimsek.springbootmonitoring.config.nativeimage;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportRuntimeHints;

/** Registers reflection hints required by Spring Boot's embedded Tomcat in native images. */
@Configuration(proxyBeanMethods = false)
@ImportRuntimeHints(TomcatProtocolRuntimeHints.class)
public class TomcatNativeHintsConfiguration {}
