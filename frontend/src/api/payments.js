import http from "./http";

export function initiatePayment(bookingId) {
  return http.post(`/bookings/${bookingId}/payments`, {
    provider: "STRIPE",
    paymentMethodToken: "mock-token-frontend",
    currency: "EUR"
  });
}
