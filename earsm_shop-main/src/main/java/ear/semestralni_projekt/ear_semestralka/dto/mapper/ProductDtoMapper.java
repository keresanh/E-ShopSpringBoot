package ear.semestralni_projekt.ear_semestralka.dto.mapper;

import ear.semestralni_projekt.ear_semestralka.dto.ProductDto;
import ear.semestralni_projekt.ear_semestralka.model.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductDtoMapper {

    ProductDto toDto(Product product);

    @Mapping(target = "categories", ignore = true)
    @Mapping(target = "ratings", ignore = true)
    Product toEntity(ProductDto productDto);
}
