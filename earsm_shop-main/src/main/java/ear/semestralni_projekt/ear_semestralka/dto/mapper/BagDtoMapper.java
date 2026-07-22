package ear.semestralni_projekt.ear_semestralka.dto.mapper;

import ear.semestralni_projekt.ear_semestralka.dto.BagDto;
import ear.semestralni_projekt.ear_semestralka.dto.BagItemDto;
import ear.semestralni_projekt.ear_semestralka.model.Bag;
import ear.semestralni_projekt.ear_semestralka.model.BagItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;

@Mapper(componentModel = "spring")
public interface BagDtoMapper {
    @Mapping(target = "userId", source = "owner.id")
    @Mapping(target = "items", source = "bagItems")
    @Mapping(target = "totalPrice", expression = "java(bag.recountTotalPrice())")
    @Mapping(target = "totalQuantity", expression = "java(bag.getTotalQuantity())")
    BagDto toDto(Bag bag);

    @Mapping(target = "id", source = "id")
    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.name")
    @Mapping(target = "productPrice", source = "product.price")
    @Mapping(target = "subtotal", expression = "java(calculateSubtotal(bagItem))")
    BagItemDto itemToDto(BagItem bagItem);

    // Helper method for the calculation
    default BigDecimal calculateSubtotal(BagItem item) {
        if (item == null || item.getProduct() == null) {
            return BigDecimal.ZERO;
        }
        return item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getAmount()));
    }
}
