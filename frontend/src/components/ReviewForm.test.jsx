import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, it, expect, vi, beforeEach } from 'vitest';
import ReviewForm from './ReviewForm';
import * as reviewService from '../services/reviewService';

vi.mock('../services/reviewService', () => ({
  createReview: vi.fn(),
}));

describe('ReviewForm', () => {
  const booking = { id: 5, serviceListingTitle: 'Monitoria de Cálculo I' };
  const reviewer = { id: 2 };

  beforeEach(() => {
    vi.resetAllMocks();
  });

  it('deve exigir uma nota antes de enviar a avaliação', async () => {
    const user = userEvent.setup();
    render(<ReviewForm booking={booking} reviewer={reviewer} onReviewed={vi.fn()} />);

    await user.click(screen.getByRole('button', { name: /enviar avaliação/i }));

    expect(await screen.findByText(/escolha uma nota/i)).toBeInTheDocument();
    expect(reviewService.createReview).not.toHaveBeenCalled();
  });

  it('deve enviar nota e comentário do agendamento concluído', async () => {
    reviewService.createReview.mockResolvedValueOnce({ id: 9, bookingId: 5, rating: 4 });
    const onReviewed = vi.fn();

    const user = userEvent.setup();
    render(<ReviewForm booking={booking} reviewer={reviewer} onReviewed={onReviewed} />);

    await user.selectOptions(screen.getByLabelText(/nota/i), '4');
    await user.type(screen.getByLabelText(/comentário/i), 'Explicou muito bem');
    await user.click(screen.getByRole('button', { name: /enviar avaliação/i }));

    expect(reviewService.createReview).toHaveBeenCalledWith({
      bookingId: 5,
      reviewerId: 2,
      rating: 4,
      comment: 'Explicou muito bem',
    });
    expect(onReviewed).toHaveBeenCalledWith(4);
  });
});
