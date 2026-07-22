package ear.semestralni_projekt.ear_semestralka.dao;

import ear.semestralni_projekt.ear_semestralka.model.Order;
import ear.semestralni_projekt.ear_semestralka.model.User;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OrderDao extends BaseDao<Order>{
    public OrderDao() {super(Order.class); }

    public int findMaxOrderNumber() {
        //using coalesce for returning first non_null argument
        Object result = entityManager.createQuery("SELECT COALESCE(MAX(o.number), 0) FROM Order o")
                .getSingleResult();
        return ((Number) result).intValue();
    }

    public List<Order> findOrdersByCustomer(User user) {
        return entityManager.createQuery(
                        "SELECT o FROM Order o WHERE o.user = :user ORDER BY o.id DESC", Order.class)
                .setParameter("user", user)
                .getResultList();
    }
}
