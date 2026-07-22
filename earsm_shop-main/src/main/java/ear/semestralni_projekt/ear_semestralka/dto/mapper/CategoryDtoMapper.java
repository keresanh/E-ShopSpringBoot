package ear.semestralni_projekt.ear_semestralka.dto.mapper;

import ear.semestralni_projekt.ear_semestralka.dto.CategoryDto;
import ear.semestralni_projekt.ear_semestralka.model.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CategoryDtoMapper {

    @Mapping(target = "parentCategoryId", source = "parentCategory.id")
    CategoryDto toDto(Category category);

    @Mapping(target = "parentCategory", ignore = true)
    @Mapping(target = "subCategories", ignore = true)
    @Mapping(target = "products", ignore = true)
    Category toEntity(CategoryDto dto);
}
