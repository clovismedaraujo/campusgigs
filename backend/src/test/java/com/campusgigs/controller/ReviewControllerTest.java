package com.campusgigs.controller;

import com.campusgigs.model.Booking;
import com.campusgigs.model.BookingStatus;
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
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ReviewControllerTest {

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

    private Booking booking(BookingStatus status) {
        return bookingRepository.save(Booking.builder()
                .serviceListing(listing)
                .client(client)
                .scheduledAt(LocalDateTime.of(2026, 12, 2, 14, 0))
                .status(status)
                .build());
    }

    private Map<String, Object> reviewRequest(Long bookingId, Long reviewerId, Integer rating) {
        Map<String, Object> body = new HashMap<>();
        body.put("bookingId", bookingId);
        body.put("reviewerId", reviewerId);
        body.put("rating", rating);
        body.put("comment", "Explicou muito bem!");
        return body;
    }

    @Test
    @DisplayName("Deve avaliar agendamento concluído e refletir média no anúncio e no agendamento")
    void shouldReviewCompletedBookingAndShowAverageOnListing() throws Exception {
        Booking completed = booking(BookingStatus.COMPLETED);

        mockMvc.perform(post("/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                reviewRequest(completed.getId(), client.getId(), 4))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.bookingId").value(completed.getId()))
                .andExpect(jsonPath("$.rating").value(4))
                .andExpect(jsonPath("$.comment").value("Explicou muito bem!"))
                .andExpect(jsonPath("$.reviewerName").value("Cliente Teste"));

        mockMvc.perform(get("/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].averageRating").value(4.0))
                .andExpect(jsonPath("$[0].reviewCount").value(1));

        mockMvc.perform(get("/bookings").param("userId", client.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].reviewRating").value(4));
    }

    @Test
    @DisplayName("Anúncio sem avaliações não tem média")
    void shouldReturnNoAverageWhenListingHasNoReviews() throws Exception {
        mockMvc.perform(get("/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].averageRating").doesNotExist())
                .andExpect(jsonPath("$[0].reviewCount").value(0));
    }

    @Test
    @DisplayName("Deve rejeitar avaliação de agendamento pendente, feita pelo prestador ou repetida")
    void shouldRejectInvalidReviews() throws Exception {
        Booking pending = booking(BookingStatus.PENDING);
        mockMvc.perform(post("/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                reviewRequest(pending.getId(), client.getId(), 5))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());

        Booking completed = booking(BookingStatus.COMPLETED);
        mockMvc.perform(post("/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                reviewRequest(completed.getId(), provider.getId(), 5))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());

        mockMvc.perform(post("/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                reviewRequest(completed.getId(), client.getId(), 5))))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                reviewRequest(completed.getId(), client.getId(), 3))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("Deve rejeitar nota fora do intervalo de 1 a 5")
    void shouldRejectRatingOutOfRange() throws Exception {
        Booking completed = booking(BookingStatus.COMPLETED);

        mockMvc.perform(post("/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                reviewRequest(completed.getId(), client.getId(), 6))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());

        mockMvc.perform(post("/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                reviewRequest(completed.getId(), client.getId(), 0))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }
}
