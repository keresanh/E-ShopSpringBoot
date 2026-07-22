package ear.semestralni_projekt.ear_semestralka.model;

import jakarta.persistence.*;

@Entity
@Table(name = "shop_bagItem")
public class BagItem extends AbstractEntity{
    @Column(nullable = false)
    private int amount;

    @ManyToOne(optional = false)
    @JoinColumn(name = "bag_id", nullable = false)
    private Bag bag;

    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    public int getAmount() {
        return amount;
    }

    public Bag getBag() {
        return bag;
    }

    public Product getProduct() {
        return product;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public void setBag(Bag bag) {
        this.bag = bag;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

}
