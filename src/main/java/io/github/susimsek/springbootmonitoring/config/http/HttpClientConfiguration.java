package io.github.susimsek.springbootmonitoring.config.http;

import io.github.susimsek.springbootmonitoring.client.JsonPlaceholderApi;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.service.registry.ImportHttpServices;

@Configuration(proxyBeanMethods = false)
@ImportHttpServices(group = "json-placeholder", types = JsonPlaceholderApi.class)
public class HttpClientConfiguration {}
