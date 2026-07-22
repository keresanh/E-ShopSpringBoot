package ear.semestralni_projekt.ear_semestralka.dto;

import java.math.BigDecimal;

public record BagItemDto(
        Integer id,
        Integer productId,
        String productName,
        BigDecimal productPrice,
        int amount,
        BigDecimal subtotal // price * amount
) {}
