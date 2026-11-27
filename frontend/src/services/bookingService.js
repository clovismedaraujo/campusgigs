const API_BASE_URL = import.meta.env.VITE_API_URL || '/api';

async function parseOrThrow(response, fallbackMessage) {
  const data = await response.json().catch(() => ({}));
  if (!response.ok) {
    throw new Error(data.message || fallbackMessage);
  }
  return data;
}

export async function createBooking(bookingData) {
  const response = await fetch(`${API_BASE_URL}/bookings`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(bookingData),
  });
  return parseOrThrow(response, 'Não foi possível solicitar o agendamento.');
}

export async function getBookings(userId) {
  const response = await fetch(`${API_BASE_URL}/bookings?userId=${encodeURIComponent(userId)}`);
  return parseOrThrow(response, 'Não foi possível carregar os agendamentos.');
}

export async function completeBooking(bookingId, userId) {
  const response = await fetch(`${API_BASE_URL}/bookings/${bookingId}/complete`, {
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ userId }),
  });
  return parseOrThrow(response, 'Não foi possível concluir o agendamento.');
}
