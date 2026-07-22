package ear.semestralni_projekt.ear_semestralka.controller;

import ear.semestralni_projekt.ear_semestralka.dto.ProductDto;
import ear.semestralni_projekt.ear_semestralka.dto.mapper.ProductDtoMapper;
import ear.semestralni_projekt.ear_semestralka.exeption.ShopNotFoundException;
import ear.semestralni_projekt.ear_semestralka.model.Product;
import ear.semestralni_projekt.ear_semestralka.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/rest/products")
public class ProductController {

    private final ProductService productService;
    private final ProductDtoMapper productDtoMapper;

    @Autowired
    public ProductController(ProductService productService, ProductDtoMapper productDtoMapper) {
        this.productService = productService;
        this.productDtoMapper = productDtoMapper;
    }

    /**
     * Get all products
     * GET /rest/products
     */
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<ProductDto> getAllProducts() {
        return productService.findAllProducts()
                .stream()
                .map(productDtoMapper::toDto)
                .toList();
    }

    /**
     * Get product details by ID
     * GET /rest/products/{id}
     */
    @GetMapping("/{id}")
    public ProductDto getProduct(@PathVariable Integer id) {
        Product product = productService.findProductById(id);
        return productDtoMapper.toDto(product);
    }

    /**
     * Search products by various filters
     * GET /rest/products/search?name=Shampoo
     * GET /rest/products/search?minPrice=10&maxPrice=50
     * GET /rest/products/search?type=Cosmetics
     */
    @GetMapping(value = "/search", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<ProductDto> searchProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String type
    ) {
        if (name != null && !name.isBlank()) {
            return productService.searchProductsByName(name)
                    .stream()
                    .map(productDtoMapper::toDto)
                    .toList();
        }

        if (minPrice != null || maxPrice != null) {
            return productService.findProductsByPriceRange(minPrice, maxPrice)
                    .stream()
                    .map(productDtoMapper::toDto)
                    .toList();
        }

        if (type != null && !type.isBlank()) {
            return productService.findProductsByType(type)
                    .stream()
                    .map(productDtoMapper::toDto)
                    .toList();
        }

        return getAllProducts();
    }

    /**
     * Create a new product
     * POST /rest/products
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public void createProduct(@RequestBody ProductDto dto) {
        Product product = productDtoMapper.toEntity(dto);
        productService.createProduct(product);
    }

    /**
     * Update an existing product
     * PUT /rest/products/{id}
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateProduct(@PathVariable Integer id,
                              @RequestBody ProductDto dto) {

        Product existing = productService.findProductById(id);
        if (existing == null) {
            throw new ShopNotFoundException("Product not found: " + id);
        }

        Product updated = productDtoMapper.toEntity(dto);
        updated.setId(id);

        productService.editProduct(updated);
    }

    /**
     * Delete a product
     * DELETE /rest/products/{id}
     */
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable Integer id) {
        Product existing = productService.findProductById(id);
        if (existing == null) {
            throw new ShopNotFoundException("Product not found: " + id);
        }
        productService.removeProduct(id);
    }
}
