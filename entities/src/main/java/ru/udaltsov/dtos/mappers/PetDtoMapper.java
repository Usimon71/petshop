package ru.udaltsov.dtos.mappers;

import ru.udaltsov.dtos.PetDto;
import ru.udaltsov.entities.pet.Pet;

import java.util.ArrayList;
import java.util.List;

public class PetDtoMapper {
    public static PetDto toDto(Pet pet) {
        PetDto petDto = new PetDto();
        petDto.setId(pet.getId());
        petDto.setName(pet.getName());
        petDto.setBirthDate(pet.getBirthDate());
        petDto.setOwnerId(pet.getOwnerId());
        petDto.setBreed(pet.getBreed());
        petDto.setColor(pet.getColor());

        List<Long> petIds = new ArrayList<>();
        if (pet.getFriends() != null) {
            for (var friend : pet.getFriends()) {
                petIds.add(friend.getId());
            }
        }
        petDto.setFriendsIds(petIds);

        return petDto;
    }

    public static Pet toEntity(PetDto petDto, Pet pet) {
        pet.setName(petDto.getName());
        pet.setBirthDate(petDto.getBirthDate());
        pet.setColor(petDto.getColor());
        pet.setBreed(petDto.getBreed());


        return pet;
    }
}
