package com.ecommerce.product.service;

import com.ecommerce.product.dto.ProductRequest;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.entity.Category;
import com.ecommerce.product.entity.Product;
import com.ecommerce.product.exception.ProductException;
import com.ecommerce.product.exception.ResourceNotFoundException;
import com.ecommerce.product.repository.CategoryRepository;
import com.ecommerce.product.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private Category electronicsCategory;
    private Product sampleProduct;
    private ProductRequest productRequest;

    @BeforeEach
    void setUp() {
        electronicsCategory = Category.builder()
                .id(1L)
                .name("Electronics")
                .slug("electronics")
                .build();

        sampleProduct = Product.builder()
                .id(10L)
                .sku("LAPTOP-PRO-15")
                .name("Pro Laptop 15-inch")
                .description("High performance laptop")
                .price(new BigDecimal("1299.99"))
                .category(electronicsCategory)
                .active(true)
                .build();

        productRequest = ProductRequest.builder()
                .sku("LAPTOP-PRO-15")
                .name("Pro Laptop 15-inch")
                .description("High performance laptop")
                .price(new BigDecimal("1299.99"))
                .categoryId(1L)
                .build();
    }

    @Test
    void createProduct_ShouldSaveAndReturnResponse_WhenValidRequest() {
        when(productRepository.existsBySku("LAPTOP-PRO-15")).thenReturn(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(electronicsCategory));
        when(productRepository.save(any(Product.class))).thenReturn(sampleProduct);

        ProductResponse response = productService.createProduct(productRequest);

        assertThat(response).isNotNull();
        assertThat(response.getSku()).isEqualTo("LAPTOP-PRO-15");
        assertThat(response.getCategoryName()).isEqualTo("Electronics");
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void createProduct_ShouldThrowException_WhenSkuExists() {
        when(productRepository.existsBySku("LAPTOP-PRO-15")).thenReturn(true);

        assertThatThrownBy(() -> productService.createProduct(productRequest))
                .isInstanceOf(ProductException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void getProductBySku_ShouldThrowException_WhenNotFound() {
        when(productRepository.findBySku("NON-EXISTENT")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getProductBySku("NON-EXISTENT"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Product not found with SKU");
    }
}
