package ru.skypro.homework.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import ru.skypro.homework.dto.NewPassword;
import ru.skypro.homework.entity.Role;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.repository.UserRepository;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserControllerPasswordTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String TEST_EMAIL =
            "pass_change_test@example.com";

    private static final String OLD_PASSWORD =
            "OldPass123!";

    private static final String NEW_PASSWORD =
            "NewStrongPass456!";

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
        userRepository.deleteAll();
        UserEntity user = new UserEntity();
        user.setEmail(TEST_EMAIL);
        user.setPassword(passwordEncoder.encode(OLD_PASSWORD));
        user.setRole(Role.USER);
        user.setFirstName("Pass");
        user.setLastName("Change");
        userRepository.save(user);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @WithMockUser(username = TEST_EMAIL, roles = "USER")
    void setPassword_success() throws Exception {
        NewPassword request = new NewPassword();
        request.setCurrentPassword(OLD_PASSWORD);
        request.setNewPassword(NEW_PASSWORD);
        mockMvc.perform(post("/users/set_password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
        UserEntity updatedUser = userRepository
                .findByEmail(TEST_EMAIL)
                .orElseThrow();
        assertFalse(
                passwordEncoder.matches(
                        OLD_PASSWORD,
                        updatedUser.getPassword()
                ),
                "Старый пароль всё ещё подходит"
        );
        assertTrue(
                passwordEncoder.matches(
                        NEW_PASSWORD,
                        updatedUser.getPassword()
                ),
                "Новый пароль не установлен"
        );
    }

    @Test
    @WithMockUser(username = TEST_EMAIL, roles = "USER")
    void setPassword_wrong_current_password() throws Exception {
        NewPassword request = new NewPassword();
        request.setCurrentPassword("WrongOldPass");
        request.setNewPassword("NewPass123!");
        mockMvc.perform(post("/users/set_password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void setPassword_unauthorized() throws Exception {
        NewPassword request = new NewPassword();
        request.setCurrentPassword(OLD_PASSWORD);
        request.setNewPassword(NEW_PASSWORD);
        mockMvc.perform(post("/users/set_password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().is5xxServerError());
        // Проверка, что пароль не изменился
        UserEntity dbUser = userRepository.findByEmail(TEST_EMAIL).orElseThrow();
        assertTrue(passwordEncoder.matches(OLD_PASSWORD, dbUser.getPassword()));
    }
}