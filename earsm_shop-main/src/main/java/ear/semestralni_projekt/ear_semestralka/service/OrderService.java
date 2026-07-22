package ear.semestralni_projekt.ear_semestralka.service;

import ear.semestralni_projekt.ear_semestralka.dao.BagDao;
import ear.semestralni_projekt.ear_semestralka.dao.OrderDao;
import ear.semestralni_projekt.ear_semestralka.dao.ProductDao;
import ear.semestralni_projekt.ear_semestralka.exeption.ShopNotFoundException;
import ear.semestralni_projekt.ear_semestralka.exeption.ValidationException;
import ear.semestralni_projekt.ear_semestralka.model.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final BagDao bagDao;
    private final OrderDao orderDao;
    private final ProductDao productDao;

    public OrderService(BagDao bagDao, OrderDao orderDao, ProductDao productDao) {
        this.bagDao = bagDao;
        this.orderDao = orderDao;
        this.productDao = productDao;
    }

    /**
     * Finds an order by its unique identifier.
     */
    @Transactional(readOnly = true)
    public Order find(Integer id) {
        Order order = orderDao.find(id);
        if (order == null) {
            throw ShopNotFoundException.create("Order", id);
        }
        return order;
    }

    /**
     * Retrieves all orders associated with a specific user.
     */
    @Transactional(readOnly = true)
    public List<Order> getAllByUser(User user) {
        if (user == null) throw new ValidationException("User must not be null");
        return orderDao.findOrdersByCustomer(user);
    }

    /**
     * Main checkout process: Converts all items from the user's shopping bag into a new Order.
     * 1. Validates stock availability for each product.
     * 2. Decreases stock levels.
     * 3. Creates OrderItems and persists the Order with 'CREATED' status.
     * 4. Clears the user's bag upon successful completion.
     */
    @Transactional
    public Order createOrderFromBag(User user) {
        if (user == null) {
            throw new ValidationException("User must be provided for checkout.");
        }

        Bag bag = bagDao.findByOwner(user)
                .orElseThrow(() -> new ShopNotFoundException("No shopping bag found for user: " + user.getId()));

        if (bag.getBagItems() == null || bag.getBagItems().isEmpty()) {
            throw new ValidationException("Bag is empty");
        }

        for (BagItem bagItem : bag.getBagItems()) {
            Product product = productDao.find(bagItem.getProduct().getId());
            if (product == null) {
                throw ShopNotFoundException.create("Product not found: ", bagItem.getProduct().getId());
            }
            if (product.getStock() < bagItem.getAmount()) {
                throw new ValidationException("Not enough stock for product: " + product.getId());
            }
        }

        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.CREATED);
        order.setNumber(nextOrderNumber());

        List<OrderItem> orderItems = new ArrayList<>();
        for (BagItem bagItem : bag.getBagItems()) {
            Product product = productDao.find(bagItem.getProduct().getId());
            product.decreaseStock(bagItem.getAmount());
            productDao.update(product);

            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setAmount(bagItem.getAmount());
            orderItem.setOrder(order);
            orderItems.add(orderItem);
        }
        order.setItems(orderItems);

        orderDao.persist(order);

        bag.getBagItems().clear();
        bagDao.update(bag);

        return order;
    }

    /**
     * Internal helper to generate a sequential order number.
     */
    private int nextOrderNumber() {
        return orderDao.findMaxOrderNumber() + 1;
    }

    /**
     * Cancels an existing order and returns items back to the stock.
     * Only works if the order belongs to the user and isn't already cancelled.
     */
    @Transactional
    public Order cancelOrder(User user, Integer orderId) {
        if (user == null || orderId == null) {
            throw new ValidationException("User and orderId must not be null");
        }

        Order managedOrder = find(orderId);

        if (!managedOrder.getUser().getId().equals(user.getId())) {
            throw new ValidationException("Order does not belong to this user");
        }

        if (managedOrder.getStatus() == OrderStatus.CANCELLED) {
            throw new ValidationException("Order already cancelled");
        }

        for (OrderItem item : managedOrder.getItems()) {
            Product product = item.getProduct();
            product.increaseStock(item.getAmount());
            productDao.update(product);
        }

        managedOrder.setStatus(OrderStatus.CANCELLED);
        orderDao.update(managedOrder);

        return managedOrder;
    }


    /**
     * Updates order status from 'CREATED' to 'CONFIRMED'.
     */
    @Transactional
    public Order confirmOrder(User user, Integer orderId) {
        if (user == null || orderId == null) {
            throw new ValidationException("User and orderId must not be null");
        }

        Order managedOrder = find(orderId);

        if (!managedOrder.getUser().getId().equals(user.getId())) {
            throw new ValidationException("Order does not belong to this user");
        }

        if (managedOrder.getStatus() != OrderStatus.CREATED) {
            throw new ValidationException("Only orders in CREATED status can be confirmed");
        }

        managedOrder.setStatus(OrderStatus.CONFIRMED);

        orderDao.update(managedOrder);
        return managedOrder;
    }
}
