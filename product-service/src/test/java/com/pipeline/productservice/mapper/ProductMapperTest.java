package com.pipeline.productservice.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.pipeline.productservice.dto.ProductRequest;
import com.pipeline.productservice.dto.ProductResponse;
import com.pipeline.productservice.entity.Product;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ProductMapperTest {

    private final ProductMapper mapper = new ProductMapper();

    @Test
    void toEntity_thenToResponse_keepsAllFields() {
        ProductRequest request = new ProductRequest("Souris", "Sans fil", new BigDecimal("39.50"), 40);

        Product entity = mapper.toEntity(request);
        ProductResponse response = mapper.toResponse(entity);

        assertThat(response.name()).isEqualTo("Souris");
        assertThat(response.description()).isEqualTo("Sans fil");
        assertThat(response.price()).isEqualByComparingTo("39.50");
        assertThat(response.quantity()).isEqualTo(40);
        assertThat(response.id()).isNull(); // l'id est attribué par la base, pas par le mapper
    }
}
