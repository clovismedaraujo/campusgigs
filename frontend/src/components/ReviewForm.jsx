import { useState } from 'react';
import { createReview } from '../services/reviewService';

export default function ReviewForm({ booking, reviewer, onReviewed }) {
  const [rating, setRating] = useState('');
  const [comment, setComment] = useState('');
  const [errorMessage, setErrorMessage] = useState('');
  const [isSubmitting, setIsSubmitting] = useState(false);

  const fieldId = `review-${booking.id}`;

  const handleSubmit = async (e) => {
    e.preventDefault();
    setErrorMessage('');

    if (!rating) {
      setErrorMessage('Escolha uma nota de 1 a 5.');
      return;
    }

    setIsSubmitting(true);
    try {
      await createReview({
        bookingId: booking.id,
        reviewerId: reviewer.id,
        rating: Number(rating),
        comment: comment.trim(),
      });
      onReviewed(Number(rating));
    } catch (err) {
      setErrorMessage(err.message);
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <form className="booking-form" onSubmit={handleSubmit} noValidate>
      <label htmlFor={`${fieldId}-rating`}>Nota do serviço</label>
      <select
        id={`${fieldId}-rating`}
        value={rating}
        onChange={(e) => setRating(e.target.value)}
      >
        <option value="">Selecione</option>
        {[5, 4, 3, 2, 1].map((n) => (
          <option key={n} value={n}>
            {'★'.repeat(n)} ({n})
          </option>
        ))}
      </select>
      <label htmlFor={`${fieldId}-comment`}>Comentário (opcional)</label>
      <input
        id={`${fieldId}-comment`}
        type="text"
        maxLength={1000}
        value={comment}
        onChange={(e) => setComment(e.target.value)}
      />
      {errorMessage && (
        <div className="alert alert-error" role="alert">
          {errorMessage}
        </div>
      )}
      <button type="submit" className="btn-secondary" disabled={isSubmitting}>
        {isSubmitting ? 'Enviando...' : 'Enviar avaliação'}
      </button>
    </form>
  );
}
