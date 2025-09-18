package ru.udaltsov.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ru.udaltsov.entities.pet.Color;

import java.time.LocalDate;
import java.util.List;

@Data
public class PetDto {
    private Long id;

    @NotBlank(message = "Name cant be empty.")
    private String name;
    private LocalDate birthDate;

    @NotBlank(message = "Breed is mandatory.")
    private String breed;
    private Color color;
    private List<Long> friendsIds;

    @NotNull(message = "Pet must have owner.")
    private Long ownerId;
}
