package ear.semestralni_projekt.ear_semestralka.model;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "shop_category")
public class Category extends AbstractEntity{
    @Basic(optional = false)
    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_parent_category")
    private Category parentCategory;


    @OneToMany(mappedBy = "parentCategory")
    private Set<Category> subCategories = new HashSet<>();

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "CategoryProduct",
            joinColumns = @JoinColumn(name = "category_id"),
            inverseJoinColumns = @JoinColumn(name = "product_id")
    )
    private Set<Product> products = new HashSet<>();

    public Category getParentCategory() {
        return parentCategory;
    }

    public String getName() {
        return name;
    }

    public Set<Category> getSubCategories() {
        return subCategories;
    }

    public Set<Product> getProducts() {
        return products;
    }

    public void setParentCategory(Category idCategory) {
        this.parentCategory = idCategory;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setSubCategories(Set<Category> categories) {
        this.subCategories = categories;
    }

    public void setProducts(Set<Product> products) {
        this.products = products;
    }
}
