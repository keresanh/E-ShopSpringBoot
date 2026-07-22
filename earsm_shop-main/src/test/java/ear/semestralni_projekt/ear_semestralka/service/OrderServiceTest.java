package ear.semestralni_projekt.ear_semestralka.service;

import ear.semestralni_projekt.ear_semestralka.dao.BagDao;
import ear.semestralni_projekt.ear_semestralka.dao.OrderDao;
import ear.semestralni_projekt.ear_semestralka.dao.ProductDao;
import ear.semestralni_projekt.ear_semestralka.exeption.ValidationException;
import ear.semestralni_projekt.ear_semestralka.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private BagDao bagDao;

    @Mock
    private OrderDao orderDao;

    @Mock
    private ProductDao productDao;

    @InjectMocks
    private OrderService orderService;
    private User user;
    private Product product;
    private Bag bag;

    @BeforeEach
    public void setUp() {
        user = new User();
        user.setId(1);
        user.setLogin("orderUser");

        product = new Product();
        product.setId(10);
        product.setStock(20);
        product.setPrice(BigDecimal.valueOf(100));

        bag = new Bag();
        bag.setOwner(user);

        BagItem item = new BagItem();
        item.setProduct(product);
        item.setAmount(5);
        bag.getBagItems().add(item);
    }

    @Test
    public void createOrderFromBagSuccessfullyReducesStockAndClearsBag() {
        when(bagDao.findByOwner(user)).thenReturn(Optional.of(bag));
        when(productDao.find(product.getId())).thenReturn(product);
        when(orderDao.findMaxOrderNumber()).thenReturn(100);

        Order result = orderService.createOrderFromBag(user);

        assertNotNull(result);
        assertEquals(OrderStatus.CREATED, result.getStatus());
        assertEquals(101, result.getNumber());
        assertEquals(15, product.getStock());
        assertTrue(bag.getBagItems().isEmpty());

        verify(productDao).update(product);
        verify(orderDao).persist(any(Order.class));
        verify(bagDao).update(bag);
    }

    @Test
    public void createOrderThrowsValidationExceptionWhenStockIsInsufficient() {
        product.setStock(2);
        when(bagDao.findByOwner(user)).thenReturn(Optional.of(bag));
        when(productDao.find(product.getId())).thenReturn(product);

        assertThrows(ValidationException.class, () -> {
            orderService.createOrderFromBag(user);
        });

        verify(orderDao, never()).persist(any(Order.class));
    }

    @Test
    public void cancelOrderReturnsStockToProduct() {
        Order order = new Order();
        order.setId(55);
        order.setUser(user);
        order.setStatus(OrderStatus.CREATED);

        OrderItem item = new OrderItem();
        item.setProduct(product);
        item.setAmount(5);
        order.getItems().add(item);

        when(orderDao.find(55)).thenReturn(order);
        orderService.cancelOrder(user, 55);

        assertEquals(25, product.getStock());
        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        verify(productDao).update(product);
        verify(orderDao).update(order);
    }

    @Test
    public void confirmOrderChangesStatusToConfirmed() {
        Order order = new Order();
        order.setId(1);
        order.setUser(user);
        order.setStatus(OrderStatus.CREATED);

        when(orderDao.find(1)).thenReturn(order);
        orderService.confirmOrder(user, 1);

        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
        verify(orderDao).update(order);
    }

    @Test
    public void cancelOrderThrowsExceptionWhenUserDoesNotOwnOrder() {
        Order order = new Order();
        User owner = new User();
        owner.setId(1);
        order.setUser(owner);

        User intruder = new User();
        intruder.setId(2);

        when(orderDao.find(100)).thenReturn(order);

        assertThrows(ValidationException.class, () -> {
            orderService.cancelOrder(intruder, 100);
        });
    }
}