package com.campusgigs.service;

import com.campusgigs.dto.BookingRequest;
import com.campusgigs.dto.BookingResponse;
import com.campusgigs.exception.InvalidBookingException;
import com.campusgigs.exception.ResourceNotFoundException;
import com.campusgigs.model.Booking;
import com.campusgigs.model.BookingStatus;
import com.campusgigs.model.ServiceListing;
import com.campusgigs.model.User;
import com.campusgigs.repository.BookingRepository;
import com.campusgigs.repository.ReviewRepository;
import com.campusgigs.repository.ServiceListingRepository;
import com.campusgigs.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ServiceListingRepository serviceListingRepository;
    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;

    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        ServiceListing listing = serviceListingRepository.findById(request.getServiceListingId())
                .orElseThrow(() -> new ResourceNotFoundException("Anúncio de serviço não encontrado."));

        User client = userRepository.findById(request.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Estudante solicitante não encontrado."));

        if (listing.getProvider().getId().equals(client.getId())) {
            throw new InvalidBookingException("Você não pode solicitar agendamento no seu próprio anúncio.");
        }

        Booking booking = Booking.builder()
                .serviceListing(listing)
                .client(client)
                .scheduledAt(request.getScheduledAt())
                .notes(request.getNotes() == null ? null : request.getNotes().trim())
                .status(BookingStatus.PENDING)
                .build();

        return BookingResponse.fromEntity(bookingRepository.save(booking));
    }

    /** Agendamentos em que o usuário é o solicitante ou o prestador, do mais recente ao mais antigo. */
    @Transactional(readOnly = true)
    public List<BookingResponse> getBookingsForUser(Long userId) {
        Map<Long, Booking> unique = new LinkedHashMap<>();
        Stream.concat(
                        bookingRepository.findByClientId(userId).stream(),
                        bookingRepository.findByServiceListingProviderId(userId).stream())
                .forEach(booking -> unique.putIfAbsent(booking.getId(), booking));

        return unique.values().stream()
                .sorted(Comparator.comparing(Booking::getScheduledAt).reversed())
                .map(this::toResponseWithReview)
                .toList();
    }

    private BookingResponse toResponseWithReview(Booking booking) {
        BookingResponse response = BookingResponse.fromEntity(booking);
        reviewRepository.findByBookingId(booking.getId())
                .ifPresent(review -> response.setReviewRating(review.getRating()));
        return response;
    }

    @Transactional
    public BookingResponse completeBooking(Long bookingId, Long userId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Agendamento não encontrado."));

        if (!booking.getServiceListing().getProvider().getId().equals(userId)) {
            throw new InvalidBookingException("Só o prestador do serviço pode concluir o agendamento.");
        }
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new InvalidBookingException("Só agendamentos pendentes podem ser concluídos.");
        }

        booking.setStatus(BookingStatus.COMPLETED);
        return BookingResponse.fromEntity(bookingRepository.save(booking));
    }
}
