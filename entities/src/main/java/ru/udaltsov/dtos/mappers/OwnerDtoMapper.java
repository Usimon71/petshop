package ru.udaltsov.dtos.mappers;

import org.springframework.stereotype.Component;
import ru.udaltsov.dtos.OwnerDto;
import ru.udaltsov.entities.owner.Owner;

import java.util.ArrayList;
import java.util.List;

@Component
public class OwnerDtoMapper {
    public static OwnerDto toDto(Owner owner) {
        OwnerDto ownerDto = new OwnerDto();
        ownerDto.setId(owner.getId());
        ownerDto.setName(owner.getName());
        ownerDto.setUserId(owner.getUserId());

        return ownerDto;
    }
}
