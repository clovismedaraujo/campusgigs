import { useState } from 'react';
import { createBooking } from '../services/bookingService';

export default function BookingRequestForm({ listing, client, onBookingCreated }) {
  const [scheduledAt, setScheduledAt] = useState('');
  const [notes, setNotes] = useState('');
  const [errorMessage, setErrorMessage] = useState('');
  const [successMessage, setSuccessMessage] = useState('');
  const [isSubmitting, setIsSubmitting] = useState(false);

  const fieldId = `booking-${listing.id}`;

  const handleSubmit = async (e) => {
    e.preventDefault();
    setErrorMessage('');
    setSuccessMessage('');

    if (!scheduledAt) {
      setErrorMessage('Informe a data e o horário desejados.');
      return;
    }

    setIsSubmitting(true);
    try {
      const created = await createBooking({
        serviceListingId: listing.id,
        clientId: client.id,
        scheduledAt,
        notes: notes.trim(),
      });
      setSuccessMessage('Agendamento solicitado! Acompanhe em "Meus agendamentos".');
      setScheduledAt('');
      setNotes('');
      onBookingCreated(created);
    } catch (err) {
      setErrorMessage(err.message);
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <form className="booking-form" onSubmit={handleSubmit} noValidate>
      <label htmlFor={`${fieldId}-date`}>Data e horário</label>
      <input
        id={`${fieldId}-date`}
        type="datetime-local"
        value={scheduledAt}
        onChange={(e) => setScheduledAt(e.target.value)}
      />
      <label htmlFor={`${fieldId}-notes`}>Observações (opcional)</label>
      <input
        id={`${fieldId}-notes`}
        type="text"
        maxLength={1000}
        placeholder="Ex.: conteúdo que precisa revisar"
        value={notes}
        onChange={(e) => setNotes(e.target.value)}
      />
      {errorMessage && (
        <div className="alert alert-error" role="alert">
          {errorMessage}
        </div>
      )}
      {successMessage && <div className="alert alert-success">{successMessage}</div>}
      <button type="submit" className="btn-secondary" disabled={isSubmitting}>
        {isSubmitting ? 'Enviando...' : 'Solicitar agendamento'}
      </button>
    </form>
  );
}
