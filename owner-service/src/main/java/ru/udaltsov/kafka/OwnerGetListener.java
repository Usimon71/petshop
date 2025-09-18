package ru.udaltsov.kafka;

import org.springframework.data.domain.Page;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Component;
import ru.udaltsov.dtos.*;
import ru.udaltsov.services.OwnerService;

@Component
public class OwnerGetListener {

    private final OwnerService ownerService;

    public OwnerGetListener(OwnerService ownerService) {
        this.ownerService = ownerService;
    }

    @KafkaListener(topics = "${spring.kafka.topics.owner.request}", groupId = "owner-group", containerFactory = "kafkaListenerContainerFactory")
    @SendTo
    public KafkaResponse<OwnerDto> listenOwnerGet(KafkaRequest<Long> request) {
        OwnerDto dto = ownerService.findOwnerById(request.getPayload());

        return new KafkaResponse<>(dto);
    }

    @KafkaListener(topics = "${spring.kafka.topics.owner.page.request}", groupId = "owner-group", containerFactory = "kafkaListenerContainerFactoryPage")
    @SendTo
    public KafkaResponse<PagedResponse<OwnerDto>> listenOwnerPage(KafkaRequest<PageConfig> request) {
        var pageConfig = request.getPayload();
        Page<OwnerDto> pages = ownerService.findAllOwners(pageConfig.page(), pageConfig.size());

        return new KafkaResponse<>(new PagedResponse<>(
                pages.stream().toList(),
                pages.getTotalElements(),
                pages.getTotalPages(),
                pages.getNumber(),
                pages.getSize()
        ));
    }

}
