import http from "./http";

/**
 * GET /passengers
 */
export function getPassengers() {
  return http.get("/passengers");
}

/**
 * POST /passengers
 */
export function createPassenger(payload) {
  return http.post("/passengers", payload);
}
