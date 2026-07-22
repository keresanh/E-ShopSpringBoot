package ear.semestralni_projekt.ear_semestralka.dto;

import java.math.BigDecimal;
import java.util.List;

public record OrderDto(
        Integer id,
        int number,
        String status,
        Integer userId,
        List<OrderItemDto> items,
        BigDecimal totalPrice
) {}
