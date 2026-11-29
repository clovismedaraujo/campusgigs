package com.campusgigs.service;

import com.campusgigs.dto.ReviewRequest;
import com.campusgigs.dto.ReviewResponse;
import com.campusgigs.exception.InvalidReviewException;
import com.campusgigs.exception.ResourceNotFoundException;
import com.campusgigs.model.Booking;
import com.campusgigs.model.BookingStatus;
import com.campusgigs.model.Review;
import com.campusgigs.repository.BookingRepository;
import com.campusgigs.repository.ReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;

    @Transactional
    public ReviewResponse createReview(ReviewRequest request) {
        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Agendamento não encontrado."));

        if (!booking.getClient().getId().equals(request.getReviewerId())) {
            throw new InvalidReviewException("Só o estudante que solicitou o serviço pode avaliá-lo.");
        }
        if (booking.getStatus() != BookingStatus.COMPLETED) {
            throw new InvalidReviewException("Só é possível avaliar um agendamento concluído.");
        }
        if (reviewRepository.findByBookingId(booking.getId()).isPresent()) {
            throw new InvalidReviewException("Este agendamento já foi avaliado.");
        }

        Review review = Review.builder()
                .booking(booking)
                .reviewer(booking.getClient())
                .rating(request.getRating())
                .comment(request.getComment() == null || request.getComment().isBlank()
                        ? null : request.getComment().trim())
                .build();

        return ReviewResponse.fromEntity(reviewRepository.save(review));
    }
}
