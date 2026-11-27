package com.campusgigs.controller;

import com.campusgigs.model.Category;
import com.campusgigs.model.ServiceListing;
import com.campusgigs.model.User;
import com.campusgigs.repository.BookingRepository;
import com.campusgigs.repository.CategoryRepository;
import com.campusgigs.repository.ReviewRepository;
import com.campusgigs.repository.ServiceListingRepository;
import com.campusgigs.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ServiceListingRepository serviceListingRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    private User provider;
    private User client;
    private ServiceListing listing;

    @BeforeEach
    void setUp() {
        cleanDatabase();

        provider = userRepository.save(User.builder()
                .name("Prestador Teste")
                .institutionalEmail("prestador@ufrn.edu.br")
                .password("$2a$10$encryptedPasswordHash")
                .build());

        client = userRepository.save(User.builder()
                .name("Cliente Teste")
                .institutionalEmail("cliente@ufrn.edu.br")
                .password("$2a$10$encryptedPasswordHash")
                .build());

        Category category = categoryRepository.save(Category.builder()
                .name("Aula Particular / Monitoria")
                .build());

        listing = serviceListingRepository.save(ServiceListing.builder()
                .title("Monitoria de Cálculo I")
                .description("Listas de exercícios e preparação para provas.")
                .price(new BigDecimal("40.00"))
                .availability("Seg e Qua à tarde")
                .category(category)
                .provider(provider)
                .build());
    }

    @AfterEach
    void tearDown() {
        cleanDatabase();
    }

    /** Apaga na ordem das chaves estrangeiras (ação 3 da retrospectiva 01). */
    private void cleanDatabase() {
        reviewRepository.deleteAll();
        bookingRepository.deleteAll();
        serviceListingRepository.deleteAll();
        categoryRepository.deleteAll();
        userRepository.deleteAll();
    }

    private Map<String, Object> bookingRequest(Long listingId, Long clientId, String scheduledAt) {
        Map<String, Object> body = new HashMap<>();
        body.put("serviceListingId", listingId);
        body.put("clientId", clientId);
        body.put("scheduledAt", scheduledAt);
        body.put("notes", "Preciso revisar derivadas.");
        return body;
    }

    private Long createBooking() throws Exception {
        String response = mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                bookingRequest(listing.getId(), client.getId(), "2026-12-02T14:00:00"))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("id").asLong();
    }

    @Test
    @DisplayName("Deve solicitar agendamento e listá-lo para o cliente e para o prestador")
    void shouldCreateBookingAndListItForClientAndProvider() throws Exception {
        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                bookingRequest(listing.getId(), client.getId(), "2026-12-02T14:00:00"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.serviceListingTitle").value("Monitoria de Cálculo I"))
                .andExpect(jsonPath("$.clientName").value("Cliente Teste"))
                .andExpect(jsonPath("$.providerId").value(provider.getId()))
                .andExpect(jsonPath("$.providerName").value("Prestador Teste"))
                .andExpect(jsonPath("$.scheduledAt").value("2026-12-02T14:00:00"));

        mockMvc.perform(get("/bookings").param("userId", client.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].clientId").value(client.getId()));

        mockMvc.perform(get("/bookings").param("userId", provider.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].providerId").value(provider.getId()));
    }

    @Test
    @DisplayName("Deve rejeitar agendamento do prestador no próprio anúncio")
    void shouldRejectBookingOnOwnListing() throws Exception {
        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                bookingRequest(listing.getId(), provider.getId(), "2026-12-02T14:00:00"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("Deve rejeitar agendamento sem data e para anúncio inexistente")
    void shouldRejectInvalidBookingRequests() throws Exception {
        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                bookingRequest(listing.getId(), client.getId(), null))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());

        mockMvc.perform(post("/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                bookingRequest(999_999L, client.getId(), "2026-12-02T14:00:00"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("Só o prestador conclui um agendamento pendente, e apenas uma vez")
    void shouldCompleteBookingOnlyByProvider() throws Exception {
        Long bookingId = createBooking();

        mockMvc.perform(patch("/bookings/{id}/complete", bookingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("userId", client.getId()))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());

        mockMvc.perform(patch("/bookings/{id}/complete", bookingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("userId", provider.getId()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        mockMvc.perform(patch("/bookings/{id}/complete", bookingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("userId", provider.getId()))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }
}
