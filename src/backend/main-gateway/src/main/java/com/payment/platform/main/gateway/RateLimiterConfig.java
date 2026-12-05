package com.payment.platform.main.gateway;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

import java.security.Principal;


@Configuration
public class RateLimiterConfig {

    private static final Logger log = LoggerFactory.getLogger(RateLimiterConfig.class);

    @Bean
    public KeyResolver userKeyResolver() {

        return exchange -> exchange.getPrincipal()
                .map(Principal::getName)
                .filter(name -> !name.isBlank())
                .map(name -> "user:" + name)
                .switchIfEmpty(
                        Mono.fromSupplier(() -> {
                            var address = exchange.getRequest()
                                    .getRemoteAddress();

                            return "ip:" + (
                                    address != null
                                            ? address.getAddress().getHostAddress()
                                            : "unknown"
                            );
                        })
                ).doOnNext(key -> log.info("Resolved rate limit key: {}", key));
    }
}

