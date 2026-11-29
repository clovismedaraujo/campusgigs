package com.campusgigs.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingRequest {

    @NotNull(message = "O anúncio do serviço é obrigatório")
    private Long serviceListingId;

    @NotNull(message = "O estudante solicitante é obrigatório")
    private Long clientId;

    @NotNull(message = "A data e o horário do agendamento são obrigatórios")
    private LocalDateTime scheduledAt;

    @Size(max = 1000, message = "As observações devem ter no máximo 1000 caracteres")
    private String notes;
}
