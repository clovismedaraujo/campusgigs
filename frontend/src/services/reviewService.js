const API_BASE_URL = import.meta.env.VITE_API_URL || '/api';

export async function createReview(reviewData) {
  const response = await fetch(`${API_BASE_URL}/reviews`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(reviewData),
  });
  const data = await response.json().catch(() => ({}));
  if (!response.ok) {
    throw new Error(data.message || 'Não foi possível enviar a avaliação.');
  }
  return data;
}
