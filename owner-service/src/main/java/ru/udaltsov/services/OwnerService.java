package ru.udaltsov.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.udaltsov.dtos.OwnerDto;
import ru.udaltsov.dtos.PetModifyDto;
import ru.udaltsov.dtos.mappers.OwnerDtoMapper;
import ru.udaltsov.entities.owner.Owner;
import ru.udaltsov.exceptions.OwnerAlreadyExistsException;
import ru.udaltsov.repositories.OwnerRepository;

@Service
@Transactional
public class OwnerService {
    private final OwnerRepository ownerRepository;

    @Autowired
    public OwnerService(
            OwnerRepository ownerRepository) {
        this.ownerRepository = ownerRepository;
    }

    public void saveOwner(OwnerDto owner) {
        if (ownerRepository.findOwnerByUserId(owner.getUserId()).isPresent()) {
            throw new OwnerAlreadyExistsException("Owner with such user already exists: " + owner.getUserId());
        }
        Owner ownerEntity = new Owner();
        ownerEntity.setName(owner.getName());
        ownerEntity.setUserId(owner.getUserId());

        ownerRepository.save(ownerEntity);
    }

    public OwnerDto findOwnerById(Long id) {
        var ownerEntity = ownerRepository.findById(id);

        return ownerEntity.map(OwnerDtoMapper::toDto).orElse(null);

    }

    public Page<OwnerDto> findAllOwners(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        return ownerRepository.findAll(pageable)
                .map(OwnerDtoMapper::toDto);
    }

    public void deleteOwnerById(Long id) {
        ownerRepository.deleteById(id);
    }

    public void deleteAllOwners() {
        ownerRepository.deleteAll();
    }

    public void updateOwner(OwnerDto ownerDto) {
        var ownerEntity = ownerRepository.findById(ownerDto.getId());
        if (ownerEntity.isEmpty()) {
            return;
        }

        ownerEntity.get().setName(ownerDto.getName());

        ownerRepository.save(ownerEntity.get());
    }

    public boolean isOwner(PetModifyDto petModifyDto) {
        var authUserId = petModifyDto.getUserId();
        var owner = ownerRepository.findById(petModifyDto.getPet().getOwnerId());
        return authUserId.equals(owner.get().getUserId());
    }
}
