package com.campusgigs.dto;

import com.campusgigs.model.Booking;
import com.campusgigs.model.BookingStatus;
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
public class BookingResponse {

    private Long id;
    private Long serviceListingId;
    private String serviceListingTitle;
    private Long clientId;
    private String clientName;
    private Long providerId;
    private String providerName;
    private LocalDateTime scheduledAt;
    private BookingStatus status;
    private String notes;
    /** Nota dada pelo solicitante; nula enquanto o agendamento não foi avaliado. */
    private Integer reviewRating;
    private LocalDateTime createdAt;

    public static BookingResponse fromEntity(Booking booking) {
        return BookingResponse.builder()
                .id(booking.getId())
                .serviceListingId(booking.getServiceListing().getId())
                .serviceListingTitle(booking.getServiceListing().getTitle())
                .clientId(booking.getClient().getId())
                .clientName(booking.getClient().getName())
                .providerId(booking.getServiceListing().getProvider().getId())
                .providerName(booking.getServiceListing().getProvider().getName())
                .scheduledAt(booking.getScheduledAt())
                .status(booking.getStatus())
                .notes(booking.getNotes())
                .createdAt(booking.getCreatedAt())
                .build();
    }
}
