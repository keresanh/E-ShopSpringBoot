package ear.semestralni_projekt.ear_semestralka.model;

import jakarta.persistence.*;

@Entity
@Table(name = "rating",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "product_id"}))
public class Rating extends AbstractEntity{

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private Integer stars; // 1..5

    public Integer getStars() {
        return stars;
    }

    public User getUser() {
        return user;
    }

    public Product getProduct() {
        return product;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public void setStars(Integer stars) {
        this.stars = stars;
    }
}