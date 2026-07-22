package ear.semestralni_projekt.ear_semestralka.dto;

import ear.semestralni_projekt.ear_semestralka.model.Role;

public record UserDto(
        Integer id,
        String login,
        String name,
        String surname,
        String email,
        String phoneNumber,
        Role role ) {}
