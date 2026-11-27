import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, it, expect, vi, beforeEach } from 'vitest';
import MyBookings from './MyBookings';
import * as bookingService from '../services/bookingService';

vi.mock('../services/bookingService', () => ({
  createBooking: vi.fn(),
  getBookings: vi.fn(),
  completeBooking: vi.fn(),
}));

const pendingBooking = {
  id: 5,
  serviceListingTitle: 'Monitoria de Cálculo I',
  clientId: 2,
  clientName: 'Cliente Teste',
  providerId: 1,
  providerName: 'Prestador Teste',
  scheduledAt: '2026-12-02T14:00:00',
  status: 'PENDING',
};

describe('MyBookings', () => {
  beforeEach(() => {
    vi.resetAllMocks();
  });

  it('deve mostrar estado vazio quando não há agendamentos', () => {
    render(<MyBookings currentUser={{ id: 2 }} bookings={[]} onBookingUpdated={vi.fn()} />);

    expect(screen.getByText(/nenhum agendamento/i)).toBeInTheDocument();
  });

  it('não deve permitir que o solicitante conclua o agendamento', () => {
    render(
      <MyBookings currentUser={{ id: 2 }} bookings={[pendingBooking]} onBookingUpdated={vi.fn()} />
    );

    expect(screen.getByText('Monitoria de Cálculo I')).toBeInTheDocument();
    expect(screen.getByText(/pendente/i)).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: /marcar como concluído/i })).not.toBeInTheDocument();
  });

  it('deve permitir que o prestador conclua um agendamento pendente', async () => {
    const completed = { ...pendingBooking, status: 'COMPLETED' };
    bookingService.completeBooking.mockResolvedValueOnce(completed);
    const onBookingUpdated = vi.fn();

    const user = userEvent.setup();
    render(
      <MyBookings
        currentUser={{ id: 1 }}
        bookings={[pendingBooking]}
        onBookingUpdated={onBookingUpdated}
      />
    );

    await user.click(screen.getByRole('button', { name: /marcar como concluído/i }));

    expect(bookingService.completeBooking).toHaveBeenCalledWith(5, 1);
    expect(onBookingUpdated).toHaveBeenCalledWith(completed);
  });
});
