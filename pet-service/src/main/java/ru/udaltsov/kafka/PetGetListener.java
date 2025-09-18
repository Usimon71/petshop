package ru.udaltsov.kafka;

import org.springframework.data.domain.Page;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Component;
import ru.udaltsov.dtos.*;
import ru.udaltsov.services.PetService;

import java.util.List;

@Component
public class PetGetListener {

    private final PetService petService;

    public PetGetListener(PetService petService) {
        this.petService = petService;
    }

    @KafkaListener(topics = "${spring.kafka.topics.pet.request}", groupId = "pet-group", containerFactory = "kafkaListenerContainerFactory")
    @SendTo
    public KafkaResponse<PetDto> listenPetGet(KafkaRequest<Long> request) {
        PetDto dto = petService.findPetById(request.getPayload());

        return new KafkaResponse<>(dto);
    }

    @KafkaListener(topics = "${spring.kafka.topics.pet.page.request}", groupId = "pet-group", containerFactory = "kafkaListenerContainerFactoryPage")
    @SendTo
    public KafkaResponse<PagedResponse<PetDto>> listenPetPage(KafkaRequest<PageConfig> request) {
        var pageConfig = request.getPayload();
        Page<PetDto> pages = petService.findAll(pageConfig.page(), pageConfig.size());

        return new KafkaResponse<>(new PagedResponse<>(
                pages.stream().toList(),
                pages.getTotalElements(),
                pages.getTotalPages(),
                pages.getNumber(),
                pages.getSize()
        ));
    }

    @KafkaListener(topics = "${spring.kafka.topics.pet.friends}", groupId = "pet-group", containerFactory = "kafkaListenerContainerFactoryFriends")
    @SendTo
    public KafkaResponse<List<PetDto>> listenPetFriends(Long petId) {
        var list = petService.findAllFriendsByPetId(petId);
        return new KafkaResponse<>(list);
    }
}
