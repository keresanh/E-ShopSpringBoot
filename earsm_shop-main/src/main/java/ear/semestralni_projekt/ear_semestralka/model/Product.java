package ear.semestralni_projekt.ear_semestralka.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@NamedQueries({
        @NamedQuery(
                name = "Product.findByType",
                query = "SELECT p FROM Product p WHERE LOWER(p.type) = LOWER(:type)"
        ),
        @NamedQuery(
                name = "Product.findByPriceRange",
                query = "SELECT p FROM Product p " +
                        "WHERE (:min IS NULL OR p.price >= :min) AND (:max IS NULL OR p.price <= :max)"
        )
})

@Entity
@Table(name = "shop_product")
public class Product extends AbstractEntity{

    @Basic(optional = false)
    @Column(nullable = false)
    private String name;

    @Basic(optional = false)
    @Column(nullable = false)
    private BigDecimal price;

    @Basic(optional = false)
    @Column(nullable = false)
    private Integer stock;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Rating> ratings = new HashSet<>();

    @ManyToMany(mappedBy = "products")
    private Set<Category> categories = new HashSet<>();

    @Basic(optional = false)
    @Column(nullable = false)
    private String description;

    @Basic(optional = false)
    @Column(nullable = false)
    private String imageUrl;

    @Basic(optional = false)
    @Column(nullable = false)
    private int size;

    @Basic(optional = false)
    @Column(nullable = false)
    private String type;

    public void decreaseStock(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be > 0");
        if (stock - quantity < 0) throw new IllegalStateException("not enough stock for product " + getId());
        stock -= quantity;
    }
    public void increaseStock(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be > 0");
        stock += quantity;
    }


    public String getName() {
        return name;
    }


    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Set<Category> getCategories() {
        return categories;
    }

    public void setCategories(Set<Category> category) {
        this.categories = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public Set<Rating> getRatings() {
        return ratings;
    }
}
