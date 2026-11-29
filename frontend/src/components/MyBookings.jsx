import { useState } from 'react';
import { completeBooking } from '../services/bookingService';
import ReviewForm from './ReviewForm';

const STATUS_LABELS = {
  PENDING: 'Pendente',
  CONFIRMED: 'Confirmado',
  COMPLETED: 'Concluído',
  CANCELLED: 'Cancelado',
};

function formatDateTime(value) {
  const date = new Date(value);
  return Number.isNaN(date.getTime())
    ? value
    : date.toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' });
}

export default function MyBookings({ currentUser, bookings, onBookingUpdated }) {
  const [errorMessage, setErrorMessage] = useState('');
  const [busyId, setBusyId] = useState(null);

  const handleComplete = async (booking) => {
    setErrorMessage('');
    setBusyId(booking.id);
    try {
      const updated = await completeBooking(booking.id, currentUser.id);
      onBookingUpdated(updated);
    } catch (err) {
      setErrorMessage(err.message);
    } finally {
      setBusyId(null);
    }
  };

  return (
    <div className="listings-board">
      <div className="board-header">
        <div>
          <span className="badge">Agenda</span>
          <h2>Meus agendamentos</h2>
        </div>
      </div>

      {errorMessage && (
        <div className="alert alert-error" role="alert">
          {errorMessage}
        </div>
      )}

      {bookings.length === 0 ? (
        <p className="empty-state">
          Nenhum agendamento ainda. Solicite um serviço no mural abaixo.
        </p>
      ) : (
        <div className="listings-grid">
          {bookings.map((booking) => {
            const isProvider = booking.providerId === currentUser.id;
            return (
              <article key={booking.id} className="listing-card">
                <div className="listing-card-top">
                  <span className="badge">{isProvider ? 'Você presta' : 'Você solicitou'}</span>
                  <span className={`status status-${booking.status.toLowerCase()}`}>
                    {STATUS_LABELS[booking.status] ?? booking.status}
                  </span>
                </div>
                <h3>{booking.serviceListingTitle}</h3>
                <div className="listing-meta">
                  <span>
                    <strong>Quando:</strong> {formatDateTime(booking.scheduledAt)}
                  </span>
                  <span>
                    <strong>{isProvider ? 'Solicitante' : 'Prestador'}:</strong>{' '}
                    {isProvider ? booking.clientName : booking.providerName}
                  </span>
                  {booking.notes && (
                    <span>
                      <strong>Observações:</strong> {booking.notes}
                    </span>
                  )}
                </div>
                {booking.reviewRating != null && (
                  <span className="review-given">
                    {isProvider ? 'Nota recebida' : 'Sua avaliação'}: {booking.reviewRating} ★
                  </span>
                )}
                {!isProvider && booking.status === 'COMPLETED' && booking.reviewRating == null && (
                  <ReviewForm
                    booking={booking}
                    reviewer={currentUser}
                    onReviewed={(rating) => onBookingUpdated({ ...booking, reviewRating: rating })}
                  />
                )}
                {isProvider && booking.status === 'PENDING' && (
                  <button
                    type="button"
                    className="btn-secondary"
                    disabled={busyId === booking.id}
                    onClick={() => handleComplete(booking)}
                  >
                    Marcar como concluído
                  </button>
                )}
              </article>
            );
          })}
        </div>
      )}
    </div>
  );
}
