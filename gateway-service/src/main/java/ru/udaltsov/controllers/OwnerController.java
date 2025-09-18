package ru.udaltsov.controllers;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;
import ru.udaltsov.dtos.OwnerDto;
import ru.udaltsov.dtos.PageConfig;
import ru.udaltsov.dtos.PagedResponse;
import ru.udaltsov.kafka.owner.GetOwnerRequestDispatchService;

import java.util.List;

@RestController
@RequestMapping("/owners")
public class OwnerController {

    private final KafkaTemplate<String, OwnerDto> kafkaTemplate;
    private final GetOwnerRequestDispatchService getOwnerRequestDispatchService;

    @Autowired
    public OwnerController(
            KafkaTemplate<String, OwnerDto> kafkaTemplate,
            GetOwnerRequestDispatchService getOwnerRequestDispatchService) {
        this.kafkaTemplate = kafkaTemplate;
        this.getOwnerRequestDispatchService = getOwnerRequestDispatchService;
    }

    @PostMapping
    public ResponseEntity<Void> createOwner(@Valid @RequestBody OwnerDto ownerDto) {
        kafkaTemplate.send("owner-create-topic", ownerDto);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/batch")
    public ResponseEntity<Void> createOwners(@Valid @RequestBody List<OwnerDto> ownerDtos) {
        ownerDtos.forEach(dto -> kafkaTemplate.send("owner-create-topic", dto));
        return ResponseEntity.accepted().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<OwnerDto> getOwnerById(@PathVariable Long id){
        try {
            var response = getOwnerRequestDispatchService.getOwner(id);
            return ResponseEntity.ok(response.getPayload());
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return ResponseEntity.status(504).build();
        }
    }

    @GetMapping
    public ResponseEntity<PagedResponse<OwnerDto>> getAllOwners(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        try {
            var response = getOwnerRequestDispatchService.getAllOwners(new PageConfig(page, size));
            return ResponseEntity.ok(response.getPayload());
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return ResponseEntity.status(504).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<OwnerDto> updateOwner(
            @PathVariable Long id,
            @RequestBody OwnerDto ownerDto
    ) {
        ownerDto.setId(id);
        kafkaTemplate.send("owner-update-topic", ownerDto);
        return ResponseEntity.accepted().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOwnerById(@PathVariable Long id) {
        OwnerDto dto = new OwnerDto();
        dto.setId(id);
        kafkaTemplate.send("owner-delete-topic", dto);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteAllOwners() {
        kafkaTemplate.send("owner-delete-all-topic", new OwnerDto());
        return ResponseEntity.noContent().build();
    }
}
