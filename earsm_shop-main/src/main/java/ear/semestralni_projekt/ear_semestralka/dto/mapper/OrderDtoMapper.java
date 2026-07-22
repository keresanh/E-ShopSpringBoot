package ear.semestralni_projekt.ear_semestralka.dto.mapper;

import ear.semestralni_projekt.ear_semestralka.dto.OrderDto;
import ear.semestralni_projekt.ear_semestralka.dto.OrderItemDto;
import ear.semestralni_projekt.ear_semestralka.model.Order;
import ear.semestralni_projekt.ear_semestralka.model.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;

@Mapper(componentModel = "spring")
public interface OrderDtoMapper {
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "totalPrice", expression = "java(order.getTotalPrice())")
    OrderDto toDto(Order order);

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.name")
    @Mapping(target = "price", source = "product.price")
    @Mapping(target = "subtotal", expression = "java(calculateSubtotal(item))")
    OrderItemDto itemToDto(OrderItem item);

    default BigDecimal calculateSubtotal(OrderItem item) {
        if (item == null || item.getProduct() == null) {
            return BigDecimal.ZERO;
        }
        return item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getAmount()));
    }
}
