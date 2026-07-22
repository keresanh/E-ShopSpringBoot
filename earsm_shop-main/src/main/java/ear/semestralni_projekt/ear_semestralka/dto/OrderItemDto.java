package ear.semestralni_projekt.ear_semestralka.dto;

import java.math.BigDecimal;

public record OrderItemDto(
        Integer id,
        Integer productId,
        String productName,
        BigDecimal price, // price at the time of viewing
        int amount,
        BigDecimal subtotal // price * amount
) {}
