package ru.udaltsov.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.udaltsov.dtos.UserDto;
import ru.udaltsov.entities.gateway.Role;
import ru.udaltsov.entities.gateway.User;
import ru.udaltsov.exceptions.UserAlreadyExistsException;
import ru.udaltsov.repositories.UserRepository;

import java.util.Set;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserDto create(UserDto userDto) {
        if (userRepository.findByUsername(userDto.getUsername()).isPresent()) {
            throw new UserAlreadyExistsException("User with this username already exists");
        }

        User user = new User();
        user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        user.setUsername(userDto.getUsername());
        user.setRoles(Set.of(Role.ROLE_USER));

        var userEntity = userRepository.save(user);

        var dto = new UserDto();
        dto.setId(userEntity.getId());
        dto.setPassword(userDto.getPassword());
        dto.setUsername(userDto.getUsername());

        return dto;
    }

    public User findUserByName(String username) {
        return userRepository.findByUsername(username).get();
    }

}
