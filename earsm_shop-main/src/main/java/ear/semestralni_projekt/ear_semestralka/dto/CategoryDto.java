package ear.semestralni_projekt.ear_semestralka.dto;

public record CategoryDto(
        Integer id,
        String name,
        Integer parentCategoryId
) {}
