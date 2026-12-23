import http from "./http";

export function searchOneWay(origin, destination, departure) {
  return http.get(
    `/flights/transport/${origin}/${destination}/${departure}`
  );
}

export function searchRoundTrip(origin, destination, departure, returnDate) {
  return http.get(
    `/flights/transport/${origin}/${destination}/${departure}/${returnDate}`
  );
}

export function getFlightById(flightId) {
  return http.get(`/flights/${flightId}`);
}

export function getAvailableDates(origin, destination, signal) {
  return http.get("/flights/available-dates", { params: { origin, destination }, signal });
}
