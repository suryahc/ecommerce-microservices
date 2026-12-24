package com.shop.productservice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class ProductControllerTest {
    @Test
    void updateExistingProductCopiesInputFieldsAndReturnsSavedProduct() {
        ProductRepository repository = mock(ProductRepository.class);
        ProductController controller = new ProductController(repository);
        Product existing = new Product();
        existing.setName("Old name");
        existing.setDescription("Old description");
        existing.setPrice(new BigDecimal("10.00"));
        existing.setStock(2);

        Product input = new Product();
        input.setName("New name");
        input.setDescription("New description");
        input.setPrice(new BigDecimal("19.95"));
        input.setStock(8);

        when(repository.findById(5L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        ResponseEntity<?> response = controller.update(5L, input);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(existing, response.getBody());
        assertEquals("New name", existing.getName());
        assertEquals("New description", existing.getDescription());
        assertEquals(new BigDecimal("19.95"), existing.getPrice());
        assertEquals(8, existing.getStock());
        verify(repository).save(existing);
    }

    @Test
    void updateMissingProductReturnsNotFoundWithoutSaving() {
        ProductRepository repository = mock(ProductRepository.class);
        ProductController controller = new ProductController(repository);
        when(repository.findById(5L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = controller.update(5L, new Product());

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
        verify(repository, never()).save(any());
    }

    @Test
    void allReturnsProductsFromRepository() {
        ProductRepository repository = mock(ProductRepository.class);
        ProductController controller = new ProductController(repository);
        List<Product> products = List.of(validProduct());
        when(repository.findAll()).thenReturn(products);

        assertSame(products, controller.all());
    }

    @Test
    void getExistingProductReturnsOkWithProduct() {
        ProductRepository repository = mock(ProductRepository.class);
        ProductController controller = new ProductController(repository);
        Product product = validProduct();
        when(repository.findById(5L)).thenReturn(Optional.of(product));

        ResponseEntity<Product> response = controller.get(5L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(product, response.getBody());
    }

    @Test
    void getMissingProductReturnsNotFound() {
        ProductRepository repository = mock(ProductRepository.class);
        ProductController controller = new ProductController(repository);
        when(repository.findById(5L)).thenReturn(Optional.empty());

        ResponseEntity<Product> response = controller.get(5L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void createValidProductSavesAndReturnsCreated() {
        ProductRepository repository = mock(ProductRepository.class);
        ProductController controller = new ProductController(repository);
        Product product = validProduct();
        when(repository.save(product)).thenReturn(product);

        ResponseEntity<?> response = controller.create(product);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(product, response.getBody());
        verify(repository).save(product);
    }

    @Test
    void createInvalidProductFieldsReturnsBadRequestWithoutSaving() {
        ProductRepository repository = mock(ProductRepository.class);
        ProductController controller = new ProductController(repository);
        Product missingName = validProduct();
        missingName.setName(null);
        Product missingPrice = validProduct();
        missingPrice.setPrice(null);
        Product nonPositivePrice = validProduct();
        nonPositivePrice.setPrice(BigDecimal.ZERO);
        Product negativeStock = validProduct();
        negativeStock.setStock(-1);

        for (Product invalidProduct : List.of(missingName, missingPrice, nonPositivePrice, negativeStock)) {
            ResponseEntity<?> response = controller.create(invalidProduct);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        }

        verify(repository, never()).save(any());
    }

    private static Product validProduct() {
        Product product = new Product();
        product.setName("Mouse");
        product.setPrice(new BigDecimal("12.50"));
        product.setStock(3);
        return product;
    }
}
