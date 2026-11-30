package com.pipeline.orderservice.config;

import java.time.Clock;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/** Beans d'infrastructure : client HTTP vers le product-service et horloge. */
@Configuration
@EnableConfigurationProperties(ProductServiceProperties.class)
public class RestClientConfig {

    /**
     * RestClient dédié au product-service : URL de base + timeouts.
     * Un service lent ne doit jamais bloquer le order-service indéfiniment.
     * Le {@link RestClient.Builder} fourni par Spring Boot apporte déjà la conversion JSON et l'observabilité.
     */
    @Bean
    RestClient productServiceRestClient(RestClient.Builder builder, ProductServiceProperties properties) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(properties.connectTimeout());
        requestFactory.setReadTimeout(properties.readTimeout());

        return builder
                .baseUrl(properties.url().toString())
                .requestFactory(requestFactory)
                .build();
    }

    /** Horloge injectable : en test, on la fixe pour obtenir des dates déterministes. */
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
