package ear.semestralni_projekt.ear_semestralka.controller;

import ear.semestralni_projekt.ear_semestralka.dto.OrderDto;
import ear.semestralni_projekt.ear_semestralka.dto.mapper.OrderDtoMapper;
import ear.semestralni_projekt.ear_semestralka.exeption.RestExceptionHandler;
import ear.semestralni_projekt.ear_semestralka.model.Order;
import ear.semestralni_projekt.ear_semestralka.model.Role;
import ear.semestralni_projekt.ear_semestralka.model.User;
import ear.semestralni_projekt.ear_semestralka.security.SecurityUtils;
import ear.semestralni_projekt.ear_semestralka.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class OrderControllerTest {

    private MockMvc mockMvc;

    @Mock
    private OrderService orderService;

    @Mock
    private OrderDtoMapper dtoMapper;

    @InjectMocks
    private OrderController orderController;

    private User testUser;
    private Order testOrder;
    private OrderDto testOrderDto;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(orderController)
                .setControllerAdvice(new RestExceptionHandler())
                .build();

        testUser = new User();
        testUser.setId(1);
        testUser.setLogin("testUser");
        testUser.setRole(Role.CUSTOMER);

        testOrder = new Order();
        testOrder.setId(100);
        testOrder.setUser(testUser);

        testOrderDto = new OrderDto(100, 1, "CREATED", 1, new ArrayList<>(), BigDecimal.TEN);
    }

    @Test
    void getMyOrdersReturnsList() throws Exception {
        try (MockedStatic<SecurityUtils> mockedSecurity = mockStatic(SecurityUtils.class)) {
            mockedSecurity.when(SecurityUtils::getCurrentUser).thenReturn(testUser);

            when(orderService.getAllByUser(testUser)).thenReturn(List.of(testOrder));
            when(dtoMapper.toDto(testOrder)).thenReturn(testOrderDto);

            mockMvc.perform(get("/rest/orders"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].id").value(100));
        }
    }

    @Test
    void getOrderReturnsOrderWhenOwnerAccesses() throws Exception {
        try (MockedStatic<SecurityUtils> mockedSecurity = mockStatic(SecurityUtils.class)) {
            mockedSecurity.when(SecurityUtils::getCurrentUser).thenReturn(testUser);

            when(orderService.find(100)).thenReturn(testOrder);
            when(dtoMapper.toDto(testOrder)).thenReturn(testOrderDto);

            mockMvc.perform(get("/rest/orders/100"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(100));
        }
    }

    @Test
    void getOrderThrowsAccessDeniedWhenAnotherUserAccesses() throws Exception {
        User intruder = new User();
        intruder.setId(2);
        intruder.setRole(Role.CUSTOMER);

        try (MockedStatic<SecurityUtils> mockedSecurity = mockStatic(SecurityUtils.class)) {
            mockedSecurity.when(SecurityUtils::getCurrentUser).thenReturn(intruder);
            when(orderService.find(100)).thenReturn(testOrder);

            mockMvc.perform(get("/rest/orders/100"))
                    .andExpect(status().isForbidden());
        }
    }

    @Test
    void createOrderReturnsCreatedStatus() throws Exception {
        try (MockedStatic<SecurityUtils> mockedSecurity = mockStatic(SecurityUtils.class)) {
            mockedSecurity.when(SecurityUtils::getCurrentUser).thenReturn(testUser);

            when(orderService.createOrderFromBag(testUser)).thenReturn(testOrder);
            when(dtoMapper.toDto(testOrder)).thenReturn(testOrderDto);

            mockMvc.perform(post("/rest/orders"))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(100));
        }
    }

    @Test
    void confirmOrderCallsService() throws Exception {
        try (MockedStatic<SecurityUtils> mockedSecurity = mockStatic(SecurityUtils.class)) {
            mockedSecurity.when(SecurityUtils::getCurrentUser).thenReturn(testUser);

            mockMvc.perform(post("/rest/orders/100/confirmation"))
                    .andExpect(status().isNoContent());

            verify(orderService).confirmOrder(testUser, 100);
        }
    }

    @Test
    void cancelOrderCallsService() throws Exception {
        try (MockedStatic<SecurityUtils> mockedSecurity = mockStatic(SecurityUtils.class)) {
            mockedSecurity.when(SecurityUtils::getCurrentUser).thenReturn(testUser);

            mockMvc.perform(post("/rest/orders/100/cancellation"))
                    .andExpect(status().isNoContent());

            verify(orderService).cancelOrder(testUser, 100);
        }
    }
}