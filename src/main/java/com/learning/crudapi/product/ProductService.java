package com.learning.crudapi.product;

import com.learning.crudapi.common.dto.PageResponse;
import com.learning.crudapi.common.exception.DuplicateResourceException;
import com.learning.crudapi.common.exception.ResourceNotFoundException;
import com.learning.crudapi.product.dto.ProductRequest;
import com.learning.crudapi.product.dto.ProductResponse;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Paginated + optionally filtered list. Not cached because the key space
     * (page, size, sort, filters) is large and the data changes often.
     */
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> search(String category, String name, Pageable pageable) {
        boolean hasCategory = StringUtils.hasText(category);
        boolean hasName = StringUtils.hasText(name);

        Page<Product> page;
        if (hasCategory && hasName) {
            page = productRepository.findByCategoryIgnoreCaseAndNameContainingIgnoreCase(category, name, pageable);
        } else if (hasCategory) {
            page = productRepository.findByCategoryIgnoreCase(category, pageable);
        } else if (hasName) {
            page = productRepository.findByNameContainingIgnoreCase(name, pageable);
        } else {
            page = productRepository.findAll(pageable);
        }
        return PageResponse.from(page, ProductResponse::from);
    }

    /** Cached by id; a repeat lookup is served from memory until evicted/expired. */
    @Cacheable(value = "product", key = "#id")
    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return productRepository.findById(id)
                .map(ProductResponse::from)
                .orElseThrow(() -> ResourceNotFoundException.of("Product", id));
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        if (productRepository.existsBySku(request.sku())) {
            throw new DuplicateResourceException("SKU already exists: " + request.sku());
        }
        Product product = new Product(
                request.name(),
                request.description(),
                request.sku(),
                request.price(),
                request.stockQuantity(),
                request.category());
        return ProductResponse.from(productRepository.save(product));
    }

    /** Refreshes the cached entry for this id with the updated value. */
    @CachePut(value = "product", key = "#id")
    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Product", id));

        if (!product.getSku().equals(request.sku()) && productRepository.existsBySku(request.sku())) {
            throw new DuplicateResourceException("SKU already exists: " + request.sku());
        }

        product.setName(request.name());
        product.setDescription(request.description());
        product.setSku(request.sku());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        product.setCategory(request.category());
        return ProductResponse.from(productRepository.save(product));
    }

    @CacheEvict(value = "product", key = "#id")
    @Transactional
    public void delete(Long id) {
        if (!productRepository.existsById(id)) {
            throw ResourceNotFoundException.of("Product", id);
        }
        productRepository.deleteById(id);
    }
}
