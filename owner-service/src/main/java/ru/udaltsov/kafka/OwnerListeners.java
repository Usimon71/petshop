package ru.udaltsov.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import ru.udaltsov.dtos.OwnerDto;
import ru.udaltsov.dtos.PetDto;
import ru.udaltsov.dtos.PetModifyDto;
import ru.udaltsov.services.OwnerService;

@Component
public class OwnerListeners {

    private final OwnerService ownerService;
    private final KafkaTemplate<String, PetDto> kafkaTemplate;

    public OwnerListeners(
            OwnerService ownerService,
            KafkaTemplate<String, PetDto> kafkaTemplate) {
        this.ownerService = ownerService;
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(
            topics = "owner-create-topic",
            groupId = "owner-group",
            containerFactory = "ownerKafkaListenerContainerFactory")
    public void handleCreateOwner(OwnerDto ownerDto) {
        ownerService.saveOwner(ownerDto);
    }

    @KafkaListener(topics = "owner-update-topic",
            groupId = "owner-group",
            containerFactory = "ownerKafkaListenerContainerFactory")
    public void handleUpdateOwner(OwnerDto ownerDto) {
        ownerService.updateOwner(ownerDto);
    }

    @KafkaListener(
            topics = "owner-delete-topic",
            groupId = "owner-group",
            containerFactory = "ownerKafkaListenerContainerFactory")
    public void handleDeleteOwner(OwnerDto ownerDto) {
        if (ownerDto.getId() != null) {
            ownerService.deleteOwnerById(ownerDto.getId());
        }
    }

    @KafkaListener(
            topics = "owner-delete-all-topic",
            groupId = "owner-group",
            containerFactory = "ownerKafkaListenerContainerFactory")
    public void handleDeleteAllOwners(OwnerDto ignored) {
        ownerService.deleteAllOwners();
    }

    @KafkaListener(
            topics = "pet-update-is_owner-topic",
            groupId = "owner-group",
            containerFactory = "ownerKafkaListenerContainerFactoryUpdatePet"
    )
    public void handleUpdateOwnerIsOwner(PetModifyDto petModifyDto) {
        if (!ownerService.isOwner(petModifyDto)) {
            return;
        }

        kafkaTemplate.send("pet-update-topic", petModifyDto.getPet());
    }

    @KafkaListener(
            topics = "pet-delete-is_owner-topic",
            groupId = "owner-group",
            containerFactory = "ownerKafkaListenerContainerFactoryUpdatePet"
    )
    public void handleDeleteOwnerIsOwner(PetModifyDto petModifyDto) {
        if (!ownerService.isOwner(petModifyDto)) {
            return;
        }

        kafkaTemplate.send("pet-delete-topic", petModifyDto.getPet());
    }
}
