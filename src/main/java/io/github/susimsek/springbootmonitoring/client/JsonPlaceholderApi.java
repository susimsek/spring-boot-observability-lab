package io.github.susimsek.springbootmonitoring.client;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange(accept = "application/json")
public interface JsonPlaceholderApi {

    @GetExchange("/posts/{id}")
    UpstreamPost findPost(@PathVariable("id") long id);
}
