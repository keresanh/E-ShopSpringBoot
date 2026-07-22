package ear.semestralni_projekt.ear_semestralka.controller;

import ear.semestralni_projekt.ear_semestralka.dto.CategoryDto;
import ear.semestralni_projekt.ear_semestralka.dto.ProductDto;
import ear.semestralni_projekt.ear_semestralka.dto.mapper.CategoryDtoMapper;
import ear.semestralni_projekt.ear_semestralka.dto.mapper.ProductDtoMapper;
import ear.semestralni_projekt.ear_semestralka.model.Category;
import ear.semestralni_projekt.ear_semestralka.service.CategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/rest/categories")
public class CategoryController {
    private final CategoryService categoryService;
    private final CategoryDtoMapper categoryDtoMapper;
    private final ProductDtoMapper productDtoMapper;

    public CategoryController(CategoryService categoryService,
                              CategoryDtoMapper categoryDtoMapper,
                              ProductDtoMapper productDtoMapper) {
        this.categoryService = categoryService;
        this.categoryDtoMapper = categoryDtoMapper;
        this.productDtoMapper = productDtoMapper;
    }

    /**
     * Get all categories
     * GET /rest/categories
     */
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<CategoryDto> getAll() {
        return categoryService.findAllCategories()
                .stream()
                .map(categoryDtoMapper::toDto)
                .toList();
    }

    /**
     * Get category by ID
     * GET /rest/categories/{id}
     */
    @GetMapping("/{id}")
    public CategoryDto getById(@PathVariable Integer id) {
        Category category = categoryService.findCategoryById(id);
        return categoryDtoMapper.toDto(category);
    }

    /**
     * Get all products in category including products from subcategories
     * GET /rest/categories/{id}/products
     */
    @GetMapping(value = "/{id}/products", produces = MediaType.APPLICATION_JSON_VALUE)
    public Set<ProductDto> getCategoryProducts(@PathVariable Integer id) {
        return categoryService.listProducts(id).stream()
                .map(productDtoMapper::toDto)
                .collect(Collectors.toSet());
    }

    /**
     * Create a new category
     * POST /rest/categories
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public void create(@RequestBody CategoryDto dto) {
        Category category = categoryDtoMapper.toEntity(dto);
        if (dto.parentCategoryId() != null) {
            Category parent = categoryService.findCategoryById(dto.parentCategoryId());
            category.setParentCategory(parent);
        }
        categoryService.createCategory(category);
    }

    /**
     * Update an existing category
     * PUT /rest/categories/{id}
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@PathVariable Integer id, @RequestBody CategoryDto dto) {
        Category category = categoryDtoMapper.toEntity(dto);
        category.setId(id);
        categoryService.editCategory(category);
    }

    /**
     * Delete a category
     * DELETE /rest/categories/{id}
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        categoryService.removeCategory(id);
    }

    /**
     * Add product to category
     * POST /rest/categories/{id}/products/{productId}
     */
    @PostMapping("/{id}/products/{productId}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addProductToCategory(@PathVariable Integer id, @PathVariable Integer productId) {
        categoryService.addProductToCategory(productId, id);
    }

    /**
     * Remove product from category
     * DELETE /rest/categories/{id}/products/{productId}
     */
    @DeleteMapping("/{id}/products/{productId}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeProductFromCategory(@PathVariable Integer id, @PathVariable Integer productId) {
        categoryService.removeProductFromCategory(productId, id);
    }

    /**
     * Move category under another category (change parent)
     * POST /rest/categories/{id}/move-under/{parentId}
     */
    @PostMapping("/{id}/move-under/{parentId}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void moveCategory(@PathVariable Integer id, @PathVariable Integer parentId) {
        categoryService.moveCategoryToSubcategory(parentId, id);
    }
}
