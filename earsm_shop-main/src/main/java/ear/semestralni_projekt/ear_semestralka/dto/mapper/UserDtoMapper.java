package ear.semestralni_projekt.ear_semestralka.dto.mapper;

import ear.semestralni_projekt.ear_semestralka.dto.UserDto;
import ear.semestralni_projekt.ear_semestralka.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserDtoMapper {
    UserDto toDto(User user);

    @Mapping(target = "name", source = "name")
    @Mapping(target = "surname", source = "surname")
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "wishlist", ignore = true)
    @Mapping(target = "bag", ignore = true)
    @Mapping(target = "ratings", ignore = true)
    User toEntity(UserDto dto);
}
