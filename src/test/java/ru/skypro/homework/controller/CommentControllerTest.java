package ru.skypro.homework.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.CreateOrUpdateComment;
import ru.skypro.homework.dto.Register;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CommentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ru.skypro.homework.service.AuthService authService;

    private static final String USER_EMAIL = "user@test.com";
    private static final String USER_PASS = "Password123!";
    private static final String ADMIN_EMAIL = "admin@test.com";
    private static final String ADMIN_PASS = "Password123!";

    private long adId;
    private long commentId;

    @BeforeEach
    void setUp() throws Exception {
        // Регистрируем через сервис
        registerUserViaService(USER_EMAIL, USER_PASS, "USER");
        registerUserViaService(ADMIN_EMAIL, ADMIN_PASS, "ADMIN");

        adId = createAd(USER_EMAIL);
        commentId = createComment(adId, USER_EMAIL, "Первый комментарий");
    }

    //Регистрируем пользователя напрямую
    private void registerUserViaService(String email, String password, String role) {
        Register registerDto = new Register();
        registerDto.setUsername(email);
        registerDto.setPassword(password);
        registerDto.setFirstName("Test");
        registerDto.setLastName("User");
        registerDto.setRole(role);
        // Вызываем метод регистрации
        authService.register(registerDto);
    }

    @Test
    void testAddComment_Success() throws Exception {
        String newCommentText = "Отличный товар, хочу купить!";
        CreateOrUpdateComment commentDto = new CreateOrUpdateComment();
        commentDto.setText(newCommentText);
        String jsonContent = objectMapper.writeValueAsString(commentDto);
        ResultActions result = mockMvc.perform(
                post("/ads/" + adId + "/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonContent)
                        .with(user(USER_EMAIL).roles("USER"))
        );
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value(newCommentText))
                .andExpect(jsonPath("$.authorFirstName").exists());
    }

    @Test
    void testUpdateComment_Forbidden_ForOtherUser() throws Exception {
        String otherUserEmail = "other@test.com";
        // Регистрируем третьего пользователя тоже через сервис
        Register otherDto = new Register();
        otherDto.setUsername(otherUserEmail);
        otherDto.setPassword("Password123!");
        otherDto.setFirstName("Other");
        otherDto.setLastName("User");
        otherDto.setRole("USER");
        authService.register(otherDto);
        String updatedText = "Я изменил этот комментарий (но я не автор)";
        CreateOrUpdateComment commentDto = new CreateOrUpdateComment();
        commentDto.setText(updatedText);
        String jsonContent = objectMapper.writeValueAsString(commentDto);
        ResultActions result = mockMvc.perform(
                put("/ads/" + adId + "/comments/" + commentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonContent)
                        .with(user(otherUserEmail).roles("USER"))
        );

        result.andExpect(status().isForbidden())
                .andExpect(content().string("Недостаточно прав"));
    }

    @Test
    void testUpdateComment_Success_ForAuthor() throws Exception {
        String updatedText = "Исправленный текст комментария автора";
        CreateOrUpdateComment commentDto = new CreateOrUpdateComment();
        commentDto.setText(updatedText);
        String jsonContent = objectMapper.writeValueAsString(commentDto);
        ResultActions result = mockMvc.perform(
                put("/ads/" + adId + "/comments/" + commentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonContent)
                        .with(user(USER_EMAIL).roles("USER"))
        );
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value(updatedText));
    }

    @Test
    void testUpdateComment_Success_ForAdmin() throws Exception {
        String updatedText = "Админ исправил комментарий пользователя";
        CreateOrUpdateComment commentDto = new CreateOrUpdateComment();
        commentDto.setText(updatedText);
        String jsonContent = objectMapper.writeValueAsString(commentDto);
        ResultActions result = mockMvc.perform(
                put("/ads/" + adId + "/comments/" + commentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonContent)
                        .with(user(ADMIN_EMAIL).roles("ADMIN"))
        );
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value(updatedText));
    }

    private long createAd(String authorEmail) throws Exception {
        CreateOrUpdateAd adDto = new CreateOrUpdateAd();
        adDto.setTitle("Тестовый велосипед");
        adDto.setPrice(10000);
        adDto.setDescription("Велосипед для тестов");
        String jsonContent = objectMapper.writeValueAsString(adDto);
        // Создаем фейковый файл изображения
        MockMultipartFile imageFile = new MockMultipartFile(
                "image", "test.jpg", "image/jpeg", new byte[10]
        );
        // Создаем файл с JSON данными
        MockMultipartFile jsonFile = new MockMultipartFile(
                "properties", "", "application/json", jsonContent.getBytes()
        );
        ResultActions result = mockMvc.perform(
                multipart("/ads")
                        .file(imageFile)
                        .file(jsonFile)
                        .with(user(authorEmail).roles("USER"))
        );
        result.andExpect(status().isCreated());
        JsonNode tree = objectMapper.readTree(result.andReturn().getResponse().getContentAsString());
        if (!tree.has("pk")) {
            throw new AssertionError("Поле 'pk' отсутствует в ответе: " + tree.toString());
        }
        return tree.get("pk").asLong();
    }

    private long createComment(long adId, String authorEmail, String text) throws Exception {
        CreateOrUpdateComment commentDto = new CreateOrUpdateComment();
        commentDto.setText(text);
        String jsonContent = objectMapper.writeValueAsString(commentDto);
        var result = mockMvc.perform(
                post("/ads/" + adId + "/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonContent)
                        .with(user(authorEmail).roles("USER"))
        );
        return objectMapper.readTree(result.andReturn().getResponse().getContentAsString()).get("pk").asLong();
    }
}