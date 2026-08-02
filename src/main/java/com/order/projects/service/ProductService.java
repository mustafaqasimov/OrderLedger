package com.order.projects.service;

import com.order.projects.dto.request.ProductCreateRequest;

import com.order.projects.dto.request.ProductUpdateRequest;
import com.order.projects.dto.response.ProductResponse;
import com.order.projects.entity.Product;
import com.order.projects.enums.ActiveStatus;
import com.order.projects.exception.error.ResourceNotFoundException;
import com.order.projects.mapper.ProductMapper;
import com.order.projects.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Log4j2
public class ProductService {

    private final ProductMapper productMapper;
    private final ProductRepository productRepository;

    public ProductResponse createProduct(ProductCreateRequest request) {
        Product product = productMapper.toEntity(request);
        product.setActive(ActiveStatus.ACTIVE);
        product = productRepository.save(product);
        return productMapper.toResponse(product);
    }

    @Transactional
    public ProductResponse updateProduct(Long id, ProductUpdateRequest request) {

        Product product = productRepository.findByIdAndActive(id, ActiveStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        log.warn("Updating product: {}", product.getId());

        productMapper.update(request, product);

        productRepository.save(product);
        log.info("Product updated successfully: {}", product.getId());

        return productMapper.toResponse(product);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findByIdAndActive(id, ActiveStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        product.setActive(ActiveStatus.INACTIVE);
        productRepository.save(product);
        log.info("Product deactivated: {}", product.getId());
    }

    public ProductResponse getProduct(Long id) {
        Product product = productRepository.findByIdAndActive(id, ActiveStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        log.info("Product retrieved successfully: {}", product.getId());
        return productMapper.toResponse(product);
    }

    public Page<ProductResponse> getAllProducts(Pageable pageable) {
        Page<Product> products = productRepository.findAllByActive(ActiveStatus.ACTIVE, pageable);
        log.info("Retrieving all active products");
        return products.map(productMapper::toResponse);
    }
}
