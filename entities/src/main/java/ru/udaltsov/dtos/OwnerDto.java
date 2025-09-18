package ru.udaltsov.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class OwnerDto {
    private Long id;

    @NotBlank(message = "Name cant be empty.")
    @Size(message = "Name must be from 2 to 50 chars", min = 2, max = 50)
    private String name;
    private List<Long> petIds;

    @NotNull
    private Long userId;
}
