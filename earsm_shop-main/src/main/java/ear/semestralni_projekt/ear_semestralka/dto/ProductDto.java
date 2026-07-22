package ear.semestralni_projekt.ear_semestralka.dto;

import java.math.BigDecimal;

public record ProductDto(Integer id,
                         String name,
                         BigDecimal price,
                         Integer stock,
                         String description,
                         String imageUrl,
                         int size,
                         String type) {
}
