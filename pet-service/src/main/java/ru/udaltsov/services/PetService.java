package ru.udaltsov.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.udaltsov.repositories.PetRepository;
import ru.udaltsov.repositories.PetSpecifications;
import ru.udaltsov.dtos.PetDto;
import ru.udaltsov.dtos.mappers.PetDtoMapper;
import ru.udaltsov.entities.pet.Color;
import ru.udaltsov.entities.pet.Pet;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class PetService {
    private final PetRepository petRepository;

    @Autowired
    public PetService(
            PetRepository petRepository) {
        this.petRepository = petRepository;
    }

    public PetDto save(PetDto petDto) {
        var pet = PetDtoMapper.toEntity(petDto, new Pet());
        pet.setOwnerId(petDto.getOwnerId());
        pet.setFriends(
                petDto.getFriendsIds().stream()
                        .map(id -> petRepository.findById(id).orElse(null))
                        .toList());

        return PetDtoMapper.toDto(petRepository.save(pet));
    }

    public PetDto findPetById(Long Id) {
        var petEntity = petRepository.findById(Id);

        return petEntity.map(PetDtoMapper::toDto).orElse(null);
    }

    public Page<PetDto> findAll(
            int page,
            int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("Id"));

        return petRepository.findAll(pageable)
                .map(PetDtoMapper::toDto);
    }

    public void deletePetById(Long id) {
        Pet pet = petRepository.findById(id).orElseThrow();
        for (Pet friend : pet.getFriends()) {
            friend.getFriends().remove(pet);
        }
        pet.getFriends().clear();

        petRepository.deleteById(id);
    }

    public void deleteAllPets() {
        petRepository.deleteAll();
    }

    public PetDto updatePet(PetDto petDto) {
        var petEntity = petRepository.findById(petDto.getId());
        if (petEntity.isEmpty()) {
            return null;
        }

        var pet = petEntity.get();
        if (petDto.getName() != null) {
            pet.setName(petDto.getName());
        }
        if (petDto.getOwnerId() != null) {
            pet.setOwnerId(petDto.getOwnerId());
        }
        if (petDto.getBreed() != null) {
            pet.setBreed(petDto.getBreed());
        }
        if (petDto.getColor() != null) {
            pet.setColor(petDto.getColor());
        }
        if (petDto.getBirthDate() != null) {
            pet.setBirthDate(petDto.getBirthDate());
        }

        List<Pet> friends = new ArrayList<>();
        petDto.getFriendsIds().forEach(friendId -> {
            if (!Objects.equals(friendId, pet.getId())) {
                friends.add(petRepository.findById(friendId).orElse(null));
            }
        });
        pet.setFriends(friends);

        return PetDtoMapper.toDto(petRepository.save(pet));
    }

    public List<PetDto> findAllFriendsByPetId(Long ownerId) {
        var petEntity = petRepository.findById(ownerId);
        if (petEntity.isEmpty()) {
            return null;
        }
        var pet = petEntity.get();

        List<PetDto> friends = new ArrayList<>();
        pet.getFriends().forEach(friend -> friends.add(PetDtoMapper.toDto(friend)));

        return friends;
    }
}
