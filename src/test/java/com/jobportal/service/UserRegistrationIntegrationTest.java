
package com.jobportal.service;

import com.jobportal.dto.RegisterRequest;
import com.jobportal.entity.User;
import com.jobportal.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:integrationdb;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
})
@Transactional
class UserRegistrationIntegrationTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void shouldRegisterUserSuccessfully() {

        // 1. Prepare registration details
        RegisterRequest request = new RegisterRequest();
        request.setName("Arun");
        request.setEmail("arun@gmail.com");
        request.setPassword("password123");

        // 2. Call the REAL UserService
        User savedUser = userService.registerUser(request);

        // 3. Check whether user was saved
        Optional<User> result =
                userRepository.findByEmail("integration@gmail.com");

        assertTrue(result.isPresent());

        // 4. Check whether the password was encrypted
        assertNotEquals(
                "password123",
                savedUser.getPassword()
        );

        assertTrue(
                passwordEncoder.matches(
                        "password123",
                        savedUser.getPassword()
                )
        );

        // 5. Check user details
        assertEquals("Arun", result.get().getName());
        assertEquals(
                "integration@gmail.com",
                result.get().getEmail()
        );
    }
}
