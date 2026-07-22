package ear.semestralni_projekt.ear_semestralka.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "shop_bag")
public class Bag extends AbstractEntity{

    @OneToOne(mappedBy = "bag")
    private User owner;

    @OneToMany(mappedBy = "bag", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<BagItem> bagItems = new ArrayList<BagItem>();

    public BigDecimal recountTotalPrice() {
        BigDecimal total = BigDecimal.ZERO;
        for (BagItem it : bagItems) {
            if (it.getProduct() == null) continue;
            BigDecimal price = it.getProduct().getPrice();
            total = total.add(price.multiply(BigDecimal.valueOf(it.getAmount())));
        }
        return total;
    }

    public int getTotalQuantity() {
        int sum = 0;
        for (BagItem it : bagItems) sum += it.getAmount();
        return sum;
    }

    public void addOrIncrease(Product product, int amount) {
        if (amount <= 0) throw new IllegalArgumentException("amount must be > 0");
        for (BagItem it : bagItems) {
            if (it.getProduct() != null && it.getProduct().equals(product)) {
                it.setAmount(it.getAmount() + amount);
                return;
            }
        }
        BagItem bagItem = new BagItem();
        bagItem.setBag(this);
        bagItem.setProduct(product);
        bagItem.setAmount(amount);
        bagItems.add(bagItem);
    }

    public void removeProduct(Product product) {
        bagItems.removeIf(it -> it.getProduct() != null && it.getProduct().equals(product));
    }

    public void clear() {
        bagItems.clear();
    }

    public List<BagItem> getBagItems() {
        return bagItems;
    }

    public User getOwner() {
        return owner;
    }


    public void setBagItems(List<BagItem> bagItems) {
        this.bagItems = bagItems;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

}
