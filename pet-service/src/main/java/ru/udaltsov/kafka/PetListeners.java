package ru.udaltsov.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.udaltsov.dtos.PetDto;
import ru.udaltsov.services.PetService;

@Component
public class PetListeners {
    private final PetService petService;

    public PetListeners(PetService petService) {
        this.petService = petService;
    }

    @KafkaListener(
            topics = "pet-create-topic",
            groupId = "pet-group",
            containerFactory = "petKafkaListenerContainerFactory")
    public void handleCreatePet(PetDto petDto) {
        petService.save(petDto);
    }

    @KafkaListener(
            topics = "pet-delete-topic",
            groupId = "pet-group",
            containerFactory = "petKafkaListenerContainerFactory")
    public void handleDeletePet(PetDto petDto) {
        if (petDto.getId() != null) {
            petService.deletePetById(petDto.getId());
        }
    }

    @KafkaListener(
            topics = "pet-delete-all-topic",
            groupId = "pet-group",
            containerFactory = "petKafkaListenerContainerFactory")
    public void handleDeleteAllPets(PetDto ignored) {
        petService.deleteAllPets();
    }

    @KafkaListener(topics = "pet-update-topic",
            groupId = "pet-group-update",
            containerFactory = "petKafkaListenerContainerFactory")
    public void handleUpdatePet(PetDto petDto) {
        petService.updatePet(petDto);
    }
}
