package com.campusgigs.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Identifica quem está executando uma ação sobre o agendamento (ex.: concluir). */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BookingActionRequest {

    @NotNull(message = "O usuário que executa a ação é obrigatório")
    private Long userId;
}
