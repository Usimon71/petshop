package ru.udaltsov.repositories;

import org.springframework.data.jpa.domain.Specification;
import ru.udaltsov.entities.pet.Color;
import ru.udaltsov.entities.pet.Pet;

public class PetSpecifications {

    public static Specification<Pet> hasColor(Color color) {
        return (root, query, cb) ->
                color == null ? null : cb.equal(root.get("color"), color);
    }

    public static Specification<Pet> hasBreed(String breed) {
        return (root, query, cb) ->
                breed == null ? null : cb.equal(root.get("breed"), breed);
    }

    public static Specification<Pet> nameContains(String name) {
        return (root, query, cb) ->
                name == null ? null :
                        cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
    }
}

