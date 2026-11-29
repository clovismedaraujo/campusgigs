import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, it, expect, vi, beforeEach } from 'vitest';
import BookingRequestForm from './BookingRequestForm';
import * as bookingService from '../services/bookingService';

vi.mock('../services/bookingService', () => ({
  createBooking: vi.fn(),
  getBookings: vi.fn(),
  completeBooking: vi.fn(),
}));

describe('BookingRequestForm', () => {
  const listing = { id: 10, title: 'Monitoria de Cálculo I', providerId: 1 };
  const client = { id: 2, name: 'Cliente Teste' };

  beforeEach(() => {
    vi.resetAllMocks();
  });

  it('deve exigir data e horário antes de solicitar o agendamento', async () => {
    const user = userEvent.setup();
    render(<BookingRequestForm listing={listing} client={client} onBookingCreated={vi.fn()} />);

    await user.click(screen.getByRole('button', { name: /solicitar agendamento/i }));

    expect(await screen.findByText(/informe a data e o horário/i)).toBeInTheDocument();
    expect(bookingService.createBooking).not.toHaveBeenCalled();
  });

  it('deve solicitar o agendamento com anúncio, solicitante, data e observações', async () => {
    const created = { id: 5, status: 'PENDING', serviceListingTitle: listing.title };
    bookingService.createBooking.mockResolvedValueOnce(created);
    const onBookingCreated = vi.fn();

    const user = userEvent.setup();
    render(
      <BookingRequestForm listing={listing} client={client} onBookingCreated={onBookingCreated} />
    );

    await user.type(screen.getByLabelText(/data e horário/i), '2026-12-02T14:00');
    await user.type(screen.getByLabelText(/observações/i), 'Revisar derivadas');
    await user.click(screen.getByRole('button', { name: /solicitar agendamento/i }));

    expect(bookingService.createBooking).toHaveBeenCalledWith({
      serviceListingId: 10,
      clientId: 2,
      scheduledAt: '2026-12-02T14:00',
      notes: 'Revisar derivadas',
    });
    expect(onBookingCreated).toHaveBeenCalledWith(created);
    expect(await screen.findByText(/agendamento solicitado/i)).toBeInTheDocument();
  });
});
