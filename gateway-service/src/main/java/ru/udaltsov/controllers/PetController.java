package ru.udaltsov.controllers;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import ru.udaltsov.dtos.PageConfig;
import ru.udaltsov.dtos.PagedResponse;
import ru.udaltsov.dtos.PetDto;
import ru.udaltsov.dtos.PetModifyDto;
import ru.udaltsov.kafka.pet.GetPetRequestDispatchService;
import ru.udaltsov.services.UserService;

import java.util.List;

@RestController
@RequestMapping("/pets")
@EnableMethodSecurity
public class PetController {
    private final UserService userService;
    private final KafkaTemplate<String, PetDto> kafkaTemplate;
    private final KafkaTemplate<String, PetModifyDto> kafkaModifyTemplate;
    private final GetPetRequestDispatchService getPetRequestDispatchService;

    @Autowired
    public PetController(KafkaTemplate<String, PetDto> kafkaTemplate,
                         GetPetRequestDispatchService getPetRequestDispatchService,
                         UserService userService,
                         KafkaTemplate<String, PetModifyDto> kafkaModifyTemplate) {
        this.kafkaTemplate = kafkaTemplate;
        this.getPetRequestDispatchService = getPetRequestDispatchService;
        this.userService = userService;
        this.kafkaModifyTemplate = kafkaModifyTemplate;
    }

    @PostMapping
    public ResponseEntity<PetDto> createPet(@Valid @RequestBody PetDto petDto) {
        kafkaTemplate.send("pet-create-topic", petDto);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/batch")
    public ResponseEntity<Void> createPets(@Valid @RequestBody List<PetDto> petDtos) {
        petDtos.forEach(petDto -> kafkaTemplate.send("pet-create-topic", petDto));
        return ResponseEntity.accepted().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PetDto> getPetById(@PathVariable Long id) {
        try {
            var response = getPetRequestDispatchService.getPet(id);
            return ResponseEntity.ok(response.getPayload());
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return ResponseEntity.status(504).build();
        }
    }

    @GetMapping
    public ResponseEntity<PagedResponse<PetDto>> getPets(
            @RequestParam(defaultValue = "0", required = false) int page,
            @RequestParam(defaultValue = "10", required = false) int size
    ) {
        try {
            return ResponseEntity.ok(getPetRequestDispatchService.getAllPets(new PageConfig(page, size)).getPayload());
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return ResponseEntity.status(504).build();
        }
    }

    @GetMapping("/{id}/friends")
    public ResponseEntity<List<PetDto>> getPetFriends(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(getPetRequestDispatchService.getFriends(id));
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return ResponseEntity.status(504).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<PetDto> updatePet(@PathVariable Long id, @RequestBody PetDto petDto) {
        petDto.setId(id);
        var currentUserName = SecurityContextHolder.getContext().getAuthentication().getName();
        var user = userService.findUserByName(currentUserName);
        kafkaModifyTemplate.send("pet-update-is_owner-topic", new PetModifyDto(user.getId(), petDto));

        return ResponseEntity.accepted().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePetById(@PathVariable Long id, @RequestBody PetDto petDto) {
        petDto.setId(id);
        var currentUserName = SecurityContextHolder.getContext().getAuthentication().getName();
        var user = userService.findUserByName(currentUserName);
        kafkaModifyTemplate.send("pet-delete-is_owner-topic", new PetModifyDto(user.getId(), petDto));

        return ResponseEntity.accepted().build();
    }

    @DeleteMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteAllPets() {
        kafkaTemplate.send("pet-delete-all-topic", new PetDto());
        return ResponseEntity.accepted().build();
    }
}
