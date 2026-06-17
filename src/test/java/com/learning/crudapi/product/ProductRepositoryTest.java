package com.learning.crudapi.product;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private TestEntityManager em;

    private Product persistProduct(String sku, String category, int stock) {
        Product p = new Product("Test " + sku, "desc", sku,
                new BigDecimal("10.00"), stock, category);
        Product saved = em.persistAndFlush(p);
        em.clear();
        return saved;
    }

    @Test
    void existsBySku_isTrueOnlyForKnownSkus() {
        persistProduct("SKU-1", "Electronics", 5);

        assertThat(productRepository.existsBySku("SKU-1")).isTrue();
        assertThat(productRepository.existsBySku("NOPE")).isFalse();
    }

    @Test
    void findByCategory_isCaseInsensitive() {
        persistProduct("SKU-A", "Electronics", 5);
        persistProduct("SKU-B", "Audio", 5);

        var page = productRepository.findByCategoryIgnoreCase("electronics",
                org.springframework.data.domain.PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().get(0).getSku()).isEqualTo("SKU-A");
    }

    @Test
    void decrementStock_succeedsWhenEnoughStock_andFailsOtherwise() {
        Product p = persistProduct("SKU-DEC", "Electronics", 5);

        int ok = productRepository.decrementStock(p.getId(), 3);
        assertThat(ok).isEqualTo(1);

        em.clear();
        assertThat(productRepository.findById(p.getId()).orElseThrow().getStockQuantity()).isEqualTo(2);

        // Asking for more than remains must not change anything (no oversell).
        int rejected = productRepository.decrementStock(p.getId(), 10);
        assertThat(rejected).isZero();

        em.clear();
        assertThat(productRepository.findById(p.getId()).orElseThrow().getStockQuantity()).isEqualTo(2);
    }

    @Test
    void incrementStock_returnsUnitsToCatalog() {
        Product p = persistProduct("SKU-INC", "Electronics", 5);

        int updated = productRepository.incrementStock(p.getId(), 4);
        assertThat(updated).isEqualTo(1);

        em.clear();
        assertThat(productRepository.findById(p.getId()).orElseThrow().getStockQuantity()).isEqualTo(9);
    }
}
