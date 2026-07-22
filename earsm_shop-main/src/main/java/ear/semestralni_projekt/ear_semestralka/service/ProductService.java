package ear.semestralni_projekt.ear_semestralka.service;

import ear.semestralni_projekt.ear_semestralka.dao.ProductDao;
import ear.semestralni_projekt.ear_semestralka.exeption.ShopNotFoundException;
import ear.semestralni_projekt.ear_semestralka.exeption.ValidationException;
import ear.semestralni_projekt.ear_semestralka.model.Product;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {
    private final ProductDao productDao;

    public ProductService(ProductDao productDao) {
        this.productDao = productDao;
    }

    /**
     * Retrieves all products available in the shop database.
     */
    @Transactional(readOnly = true)
    public List<Product> findAllProducts(){
        return productDao.findAll();
    }

    /**
     * Finds a single product by its ID.
     */
    @Transactional(readOnly = true)
    public Product findProductById(Integer id) {
        final Product product = productDao.find(id);
        if (product == null) {
            throw ShopNotFoundException.create("Product", id);
        }
        return product;
    }

    /**
     * Searches for products where the name contains the provided query string.
     */
    @Transactional(readOnly = true)
    public List<Product> searchProductsByName(String query) {
        return productDao.findProductsByName(query);
    }

    /**
     * Filters products within a specific price range.
     */
    @Transactional(readOnly = true)
    public List<Product> findProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return productDao.findByPriceRange(minPrice, maxPrice);
    }

    /**
     * Retrieves products belonging to a specific type or category tag.
     */
    @Transactional(readOnly = true)
    public List<Product> findProductsByType(String type) {
        return productDao.findByType(type);
    }

    /**
     * Creates and persists a new product record.
     */
    @Transactional
    public void createProduct(Product product) {
        if (product == null) {
            throw new ValidationException("Product must not be null");
        }

        if (product.getName() == null || product.getName().isBlank()) {
            throw new ValidationException("product name must not be empty");
        }

        productDao.persist(product);
    }

    /**
     * Updates an existing product's details.
     * Fetches the current entity from the database and updates its fields.
     */
    @Transactional
    public void editProduct(Product updated) {
        if (updated == null || updated.getId() == null) {
            throw new ValidationException("Updated product and its ID must not be null");
        }

        Product existing = productDao.find(updated.getId());
        if (existing == null) {
            throw ShopNotFoundException.create("Product ", updated.getId());
        }

        existing.setName(updated.getName());
        existing.setPrice(updated.getPrice());
        existing.setDescription(updated.getDescription());
        existing.setStock(updated.getStock());
        existing.setImageUrl(updated.getImageUrl());
        existing.setSize(updated.getSize());
        existing.setType(updated.getType());
        productDao.update(existing);
    }

    /**
     * Removes a product from the database by its ID.
     */
    @Transactional
    public void removeProduct(Integer productId) {
        if (productId == null) {
            throw new ValidationException("Product ID must not be null");
        }

        Product product = productDao.find(productId);
        if (product == null) {
            throw ShopNotFoundException.create("Product ", productId);
        }
        productDao.delete(product);
    }
}
