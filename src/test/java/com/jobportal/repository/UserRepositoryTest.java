package com.jobportal.repository;

import com.jobportal.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldFindUserByEmail() {

        User user = new User(
                "Arun",
                "arun@gmail.com",
                "hashedPassword"
        );

        userRepository.save(user);

        Optional<User> result =
                userRepository.findByEmail("arun@gmail.com");

        assertTrue(result.isPresent());

        assertEquals("arun@gmail.com",
                result.get().getEmail());
    }
}