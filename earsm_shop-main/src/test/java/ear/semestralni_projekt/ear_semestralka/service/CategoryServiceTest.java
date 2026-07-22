package ear.semestralni_projekt.ear_semestralka.service;

import ear.semestralni_projekt.ear_semestralka.dao.CategoryDao;
import ear.semestralni_projekt.ear_semestralka.dao.ProductDao;
import ear.semestralni_projekt.ear_semestralka.model.Product;
import ear.semestralni_projekt.ear_semestralka.model.Category;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

public class CategoryServiceTest {
    private CategoryDao categoryDao;
    private ProductDao productDao;
    private CategoryService categoryService;

    @BeforeEach
    void setup() {
        categoryDao = mock(CategoryDao.class);
        productDao = mock(ProductDao.class);
        categoryService = new CategoryService(categoryDao, productDao);
    }

    private static Category cat(int id) {
        Category c = new Category();
        c.setProducts(new HashSet<>());
        c.setId(id);
        c.setSubCategories(new HashSet<>());
        return c;
    }

    private static Product prod(int id) {
        Product p = new Product();
        p.setId(id);
        p.setCategories(new HashSet<>());
        return p;
    }

    @Test
    void listProducts_returnsUnion_recursively_withoutDuplicates() {
        Category root = cat(1);
        Category c1 = cat(2);
        Category c2 = cat(3);

        c1.setParentCategory(root);
        root.getSubCategories().add(c1);

        c2.setParentCategory(root);
        root.getSubCategories().add(c2);

        Product p1 = prod(10);
        Product p2 = prod(11);
        Product p3 = prod(12);

        root.getProducts().add(p1);
        c1.getProducts().add(p1);
        c1.getProducts().add(p2);
        c2.getProducts().add(p3);

        when(categoryDao.find(1)).thenReturn(root);
        when(categoryDao.find(2)).thenReturn(c1);
        when(categoryDao.find(3)).thenReturn(c2);

        Set<Product> res = categoryService.listProducts(1);

        assertTrue(res.contains(p1));
        assertTrue(res.contains(p2));
        assertTrue(res.contains(p3));
        assertEquals(3, res.size(), "should contain 3 unique products");
    }

    @Test
    void addProduct_linksBothSides_andIsIdempotent() {
        Category cat = cat(1);
        Product pr = prod(10);

        when(categoryDao.find(1)).thenReturn(cat);
        when(productDao.find(10)).thenReturn(pr);

        categoryService.addProductToCategory(10, 1);
        categoryService.addProductToCategory(10, 1);

        assertTrue(cat.getProducts().contains(pr), "category should contain product");
        assertTrue(pr.getCategories().contains(cat), "product should contain category");
        assertEquals(1, cat.getProducts().size(), "no duplicates in category");
        assertEquals(1, pr.getCategories().size(), "no duplicates in product");

        verify(categoryDao, atLeastOnce()).update(cat);
        verify(productDao, atLeastOnce()).update(pr);
    }

    @Test
    void editCategory_shouldChangeNameAndSubcategories() {
        Category existing = new Category();
        existing.setId(1);
        existing.setName("Old name");

        Category sub1 = new Category();
        sub1.setName("sub1");
        Set<Category> newSubs = new HashSet<>();
        newSubs.add(sub1);

        Category updated = new Category();
        updated.setId(1);
        updated.setName("New name");
        updated.setSubCategories(newSubs);

        when(categoryDao.find(1)).thenReturn(existing);

        categoryService.editCategory(updated);

        verify(categoryDao).update(existing);
        assertEquals("New name", existing.getName());
        assertEquals(1, existing.getSubCategories().size());
    }
}
