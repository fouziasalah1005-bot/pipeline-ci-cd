package com.pipeline.orderservice.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withResourceNotFound;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.pipeline.orderservice.client.impl.ProductRestClient;
import com.pipeline.orderservice.dto.ProductDto;
import com.pipeline.orderservice.exception.ProductServiceUnavailableException;
import com.pipeline.orderservice.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

/** Vérifie l'appel HTTP vers le product-service avec un faux serveur : aucun service réel n'est démarré. */
class ProductRestClientTest {

    private static final String BASE_URL = "http://product-service";

    private MockRestServiceServer server;
    private ProductClient productClient;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        server = MockRestServiceServer.bindTo(builder).build();
        productClient = new ProductRestClient(builder.build());
    }

    @Test
    void getProductById_readsJsonResponse() {
        server.expect(requestTo(BASE_URL + "/api/products/1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"id": 1, "name": "Clavier", "description": "AZERTY", "price": 89.90, "quantity": 25}
                        """, MediaType.APPLICATION_JSON));

        ProductDto product = productClient.getProductById(1L);

        assertThat(product.name()).isEqualTo("Clavier");
        assertThat(product.price()).isEqualByComparingTo("89.90");
        assertThat(product.quantity()).isEqualTo(25);
        server.verify();
    }

    @Test
    void getProductById_404_throwsResourceNotFound() {
        server.expect(requestTo(BASE_URL + "/api/products/9")).andRespond(withResourceNotFound());

        assertThatThrownBy(() -> productClient.getProductById(9L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Produit introuvable : 9");
    }

    @Test
    void getProductById_serverError_throwsServiceUnavailable() {
        server.expect(requestTo(BASE_URL + "/api/products/1")).andRespond(withServerError());

        assertThatThrownBy(() -> productClient.getProductById(1L))
                .isInstanceOf(ProductServiceUnavailableException.class);
    }
}
