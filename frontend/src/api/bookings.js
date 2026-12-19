import http from "./http";

/**
 * GET /bookings/{bookingId}
 */
export function getBookingById(bookingId) {
  return http.get(`/bookings/${bookingId}`);
}

/**
 * POST /bookings
 */
export function createBooking() {
  return http.post("/bookings");
}

/**
 * POST /bookings/{bookingId}/items
 */
export function addItemToBooking(bookingId, payload) {
  return http.post(`/bookings/${bookingId}/items`, payload);
}

