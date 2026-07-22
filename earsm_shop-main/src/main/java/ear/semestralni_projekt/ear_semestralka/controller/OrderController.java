package ear.semestralni_projekt.ear_semestralka.controller;

import ear.semestralni_projekt.ear_semestralka.dto.OrderDto;
import ear.semestralni_projekt.ear_semestralka.dto.mapper.OrderDtoMapper;
import ear.semestralni_projekt.ear_semestralka.model.Order;
import ear.semestralni_projekt.ear_semestralka.model.Role;
import ear.semestralni_projekt.ear_semestralka.model.User;
import ear.semestralni_projekt.ear_semestralka.security.SecurityUtils;
import ear.semestralni_projekt.ear_semestralka.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/rest/orders")
@PreAuthorize("hasRole('CUSTOMER')")
public class OrderController {

    private final OrderService orderService;
    private final OrderDtoMapper dtoMapper;

    public OrderController(OrderService orderService, OrderDtoMapper dtoMapper) {
        this.orderService = orderService;
        this.dtoMapper = dtoMapper;
    }

    /**
     * Get the current user's order history
     * GET /rest/orders
     */
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<OrderDto> getMyOrders() {
        User currentUser = SecurityUtils.getCurrentUser();
        return orderService.getAllByUser(currentUser).stream()
                .map(dtoMapper::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Get details of a specific order
     * GET /rest/orders/{id}
     */
    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public OrderDto getOrder(@PathVariable Integer id) {
        Order order = orderService.find(id);
        // Additional security check: does the order belong to the user
        User currentUser = SecurityUtils.getCurrentUser();
        if (!order.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You do not have access to this order");
        }
        return dtoMapper.toDto(order);
    }

    /**
     * Create order from current cart
     * POST /rest/orders
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderDto createOrder() {
        User currentUser = SecurityUtils.getCurrentUser();
        Order order = orderService.createOrderFromBag(currentUser);
        return dtoMapper.toDto(order);
    }

    /**
     * Confirm the order
     * POST /rest/orders/{id}/confirmation
     */
    @PostMapping(value = "/{id}/confirmation")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirmOrder(@PathVariable Integer id) {
        User currentUser = SecurityUtils.getCurrentUser();
        orderService.confirmOrder(currentUser, id);
    }

    /**
     * Cancel order
     * POST /rest/orders/{id}/cancellation
     */
    @PostMapping(value = "/{id}/cancellation")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelOrder(@PathVariable Integer id) {
        User currentUser = SecurityUtils.getCurrentUser();
        orderService.cancelOrder(currentUser, id);
    }
}
