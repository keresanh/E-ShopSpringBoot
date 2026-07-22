package ear.semestralni_projekt.ear_semestralka.service;

import ear.semestralni_projekt.ear_semestralka.dao.ProductDao;
import ear.semestralni_projekt.ear_semestralka.exeption.ShopNotFoundException;
import ear.semestralni_projekt.ear_semestralka.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    private ProductDao productDao;
    private ProductService productService;

    @BeforeEach
    void setUp() {
        productDao = mock(ProductDao.class);
        productService = new ProductService(productDao);
    }

    private Product createTestProduct(Integer id, String name, BigDecimal price, int stock, String type) {
        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setPrice(price);
        product.setStock(stock);
        product.setType(type);
        return product;
    }

    @Test
    void findAllProducts_ShouldReturnAllProducts() {
        Product product1 = createTestProduct(1, "Lipstick", new BigDecimal("100"), 10, "Cosmetics");
        Product product2 = createTestProduct(2, "Perfume", new BigDecimal("200"), 5, "Cosmetics");

        when(productDao.findAll()).thenReturn(List.of(product1, product2));

        List<Product> result = productService.findAllProducts();

        assertEquals(2, result.size());
        assertEquals(List.of(product1, product2), result);
        verify(productDao).findAll();
    }

    @Test
    void findAllProducts_ShouldReturnEmptyListWhenNoProducts() {
        when(productDao.findAll()).thenReturn(List.of());

        List<Product> result = productService.findAllProducts();

        assertTrue(result.isEmpty());
        verify(productDao).findAll();
    }

    @Test
    void findProductById_ShouldReturnProductWhenExists() {
        Product product = createTestProduct(1, "Face Cream", new BigDecimal("50"), 10, "Skincare");
        when(productDao.find(1)).thenReturn(product);

        Product result = productService.findProductById(1);

        assertEquals(product, result);
        verify(productDao).find(1);
    }

    @Test
    void findProductById_ShouldThrowWhenNotFound() {
        when(productDao.find(999)).thenReturn(null);

        assertThrows(ShopNotFoundException.class, () -> productService.findProductById(999));

        verify(productDao).find(999);
    }

    @Test
    void searchProductsByName_ShouldReturnMatchingProducts() {
        Product product1 = createTestProduct(1, "Face Cream", new BigDecimal("1000"), 5, "Skincare");
        Product product2 = createTestProduct(2, "Hand Cream", new BigDecimal("800"), 3, "Skincare");

        when(productDao.findProductsByName("cream")).thenReturn(List.of(product1, product2));

        List<Product> result = productService.searchProductsByName("cream");

        assertEquals(2, result.size());
        verify(productDao).findProductsByName("cream");
    }

    @Test
    void searchProductsByName_ShouldReturnEmptyListWhenNoMatches() {
        when(productDao.findProductsByName("nonexistent")).thenReturn(List.of());

        List<Product> result = productService.searchProductsByName("nonexistent");

        assertTrue(result.isEmpty());
        verify(productDao).findProductsByName("nonexistent");
    }


    @Test
    void findProductsByPriceRange_ShouldHandleNullMinPrice() {
        Product product1 = createTestProduct(1, "Lip Balm", new BigDecimal("50"), 10, "Cosmetics");
        Product product2 = createTestProduct(2, "Perfume", new BigDecimal("150"), 5, "Cosmetics");

        when(productDao.findByPriceRange(null, new BigDecimal("100")))
                .thenReturn(List.of(product1));

        List<Product> result = productService.findProductsByPriceRange(null, new BigDecimal("100"));

        assertEquals(1, result.size());
        assertEquals(product1, result.get(0));
        verify(productDao).findByPriceRange(null, new BigDecimal("100"));
    }

    @Test
    void findProductsByPriceRange_ShouldHandleNullMaxPrice() {
        Product product1 = createTestProduct(1, "Lip Balm", new BigDecimal("50"), 10, "Cosmetics");
        Product product2 = createTestProduct(2, "Perfume", new BigDecimal("150"), 5, "Cosmetics");

        when(productDao.findByPriceRange(new BigDecimal("100"), null))
                .thenReturn(List.of(product2));

        List<Product> result = productService.findProductsByPriceRange(new BigDecimal("100"), null);

        assertEquals(1, result.size());
        assertEquals(product2, result.get(0));
        verify(productDao).findByPriceRange(new BigDecimal("100"), null);
    }

    @Test
    void findProductsByType_ShouldReturnProductsOfType() {
        Product skincare1 = createTestProduct(1, "Face Cream", new BigDecimal("1000"), 5, "Skincare");
        Product skincare2 = createTestProduct(2, "Body Lotion", new BigDecimal("500"), 10, "Skincare");

        when(productDao.findByType("Skincare"))
                .thenReturn(List.of(skincare1, skincare2));

        List<Product> result = productService.findProductsByType("Skincare");

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(p -> "Skincare".equals(p.getType())));
        verify(productDao).findByType("Skincare");
    }
}
