package ear.semestralni_projekt.ear_semestralka.dto.mapper;

import ear.semestralni_projekt.ear_semestralka.dto.RatingDto;
import ear.semestralni_projekt.ear_semestralka.model.Rating;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RatingDtoMapper {
    @Mapping(target = "productId", source = "product.id")
    RatingDto toDto(Rating rating);
}
