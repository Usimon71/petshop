package ru.udaltsov.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserDto {
    private Long id;

    @NotBlank(message = "Name cant be empty.")
    @Size(message = "Name must be from 2 to 50 chars", min = 2, max = 50)
    private String username;

    @NotBlank
    private String password;
}
