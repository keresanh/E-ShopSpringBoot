package ear.semestralni_projekt.ear_semestralka.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "shop_order")
public class Order extends AbstractEntity{
    @Basic(optional = false)
    @Column(nullable = false)
    private int number;

    @Basic(optional = false)
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private OrderStatus status;


    @OneToMany(mappedBy = "order", cascade = CascadeType.PERSIST, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<OrderItem> items = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    public BigDecimal getTotalPrice() {
        java.math.BigDecimal total = java.math.BigDecimal.ZERO;
        for (OrderItem item : items) {
            if (item.getProduct() != null) {
                total = total.add(item.getProduct().getPrice().multiply(java.math.BigDecimal.valueOf(item.getAmount())));
            }
        }
        return total;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
