package ru.udaltsov.security;

import org.springframework.stereotype.Component;
import ru.udaltsov.dtos.PetModifyDto;
import ru.udaltsov.kafka.GetOwnerRequestDispatchService;
import ru.udaltsov.repositories.PetRepository;

@Component
public class PetSecurity {
    private final PetRepository petRepository;
    private final GetOwnerRequestDispatchService getOwnerRequestDispatchService;

    public PetSecurity(PetRepository petRepository,
                       GetOwnerRequestDispatchService getOwnerRequestDispatchService) {
        this.petRepository = petRepository;
        this.getOwnerRequestDispatchService = getOwnerRequestDispatchService;
    }

    public boolean isOwner(PetModifyDto petDto) throws Exception {
        var pet = petDto.getPet();
        System.out.println("UserId:" + petDto.getUserId());
        System.out.println("PetDtoId:" + pet.getId());
        var petEntity = petRepository.findById(pet.getId()).get();
        System.out.println("PetId:" + petEntity.getId());
        Long ownerId = petEntity.getOwnerId();
        var owner = getOwnerRequestDispatchService.getOwner(ownerId).getPayload();
        System.out.println("OwnerId:" + ownerId);

        return owner.getUserId().equals(petDto.getUserId());
    }
}
