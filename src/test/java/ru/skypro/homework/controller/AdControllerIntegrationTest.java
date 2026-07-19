package ru.skypro.homework.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.Ads;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.repository.AdRepository;
import ru.skypro.homework.repository.UserRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.fileUpload;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static ru.skypro.homework.constants.AppConstants.IMAGE_UPLOAD_DIR;

@SpringBootTest
@AutoConfigureMockMvc
class AdControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AdRepository adRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private CreateOrUpdateAd validAdDto;
    private byte[] imageBytes;
    private static final String TEST_EMAIL = "test@user.com";

    @BeforeEach
    void setUp() {
        // Подготовка валидных данных для объявления
        validAdDto = new CreateOrUpdateAd();
        validAdDto.setTitle("Тест велосипед");
        validAdDto.setPrice(5000);
        validAdDto.setDescription("Велосипед для теста, в отличном состоянии.");

        // Создаем фейковый файл изображения
        imageBytes = new byte[]{37, 80, 78, 71, 13, 10, 26, 10};

        // СОЗДАЕМ ПОЛЬЗОВАТЕЛЯ В БД, если его еще нет
        if (userRepository.findByEmail(TEST_EMAIL).isEmpty()) {
            UserEntity user = new UserEntity();
            user.setEmail(TEST_EMAIL);
            user.setPassword(passwordEncoder.encode("password123"));
            userRepository.save(user);
            System.out.println("Пользователь " + TEST_EMAIL + " создан в БД для теста.");
        }
    }

    @AfterEach
    void tearDown() throws IOException {
        // Удаляем файлы
        Path uploadDir = Paths.get(IMAGE_UPLOAD_DIR);
        if (Files.exists(uploadDir)) {
            Files.walk(uploadDir)
                    .filter(path -> !path.equals(uploadDir))
                    .forEach(path -> {
                        try {
                            Files.delete(path);
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    });
        }

        // Очищаем таблицу объявлений
        adRepository.deleteAll();

        System.out.println("База данных и файлы очищены после теста.");
    }

    // Создание объявления авторизованным пользователем
    @Test
    @WithMockUser(username = TEST_EMAIL, roles = {"USER"})
    void testCreateAd_Success() throws Exception {
        MockMultipartFile adPropertiesFile = new MockMultipartFile(
                "properties",
                "",
                MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(validAdDto)
        );

        MockMultipartFile imageFile = new MockMultipartFile(
                "image",
                "test.png",
                MediaType.IMAGE_PNG_VALUE,
                imageBytes
        );

        ResultActions result = mockMvc.perform(fileUpload("/ads")
                .file(adPropertiesFile)
                .file(imageFile));

        result.andExpect(status().isCreated());
        System.out.println("Объявление успешно создано!");
    }

    // Получение списка своих объявлений
    @Test
    @WithMockUser(username = "test@user.com", roles = {"USER"})
    void testGetMyAds_ContainsNewAd() throws Exception {
        createAd();

        ResultActions result = mockMvc.perform(get("/ads/me")
                .contentType(MediaType.APPLICATION_JSON));

        result.andExpect(status().isOk());

        String responseBody = result
                .andReturn()
                .getResponse()
                .getContentAsString(java.nio.charset.StandardCharsets.UTF_8);

        Ads adsResponse = objectMapper.readValue(responseBody, Ads.class);

        assertThat(adsResponse).isNotNull();
        assertThat(adsResponse.getCount()).isEqualTo(1);
        assertThat(adsResponse.getResults()).hasSize(1);

        var ad = adsResponse.getResults().get(0);
        assertThat(ad.getTitle()).isEqualTo("Тест велосипед");
        assertThat(ad.getPrice()).isEqualTo(5000);

        System.out.println("Список своих объявлений проверен успешно!");
    }

    // Вспомогательный метод для создания объявления внутри других тестов
    private void createAd() throws Exception {
        MockMultipartFile adPropertiesFile = new MockMultipartFile(
                "properties",
                "",
                MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(validAdDto)
        );

        MockMultipartFile imageFile = new MockMultipartFile(
                "image",
                "test.png",
                MediaType.IMAGE_PNG_VALUE,
                imageBytes
        );

        mockMvc.perform(fileUpload("/ads")
                        .file(adPropertiesFile)
                        .file(imageFile))
                .andExpect(status().isCreated());
    }

    // Дополнительный сценарий: Попытка создать объявление без авторизации
    @Test
    void testCreateAd_Unauthorized() throws Exception {
        MockMultipartFile adPropertiesFile = new MockMultipartFile(
                "properties",
                "",
                MediaType.APPLICATION_JSON_VALUE,
                objectMapper.writeValueAsBytes(validAdDto)
        );

        ResultActions result = mockMvc.perform(fileUpload("/ads")
                .file(adPropertiesFile));

        // Ожидается 401 Unauthorized
        result.andExpect(status().isForbidden());
    }
}