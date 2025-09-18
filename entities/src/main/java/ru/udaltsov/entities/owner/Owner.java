package ru.udaltsov.entities.owner;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Entity(name = "owners")
@Data
public class Owner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "owner_id")
    private Long id;

    private String name;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    private Long userId;
}
