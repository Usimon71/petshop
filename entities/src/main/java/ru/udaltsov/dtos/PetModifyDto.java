package ru.udaltsov.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PetModifyDto {
    private Long userId;
    private PetDto pet;
}
