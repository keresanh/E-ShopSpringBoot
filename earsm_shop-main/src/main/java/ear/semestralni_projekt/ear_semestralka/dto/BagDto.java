package ear.semestralni_projekt.ear_semestralka.dto;

import java.math.BigDecimal;
import java.util.List;

public record BagDto(
        Integer id,
        Integer userId,
        List<BagItemDto> items,
        BigDecimal totalPrice,
        int totalQuantity,
        boolean isTemporary
) {}
