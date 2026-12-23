import http from "./http";

export function suggestAirports(query, limit = 8, signal) {
  return http.get("/airports/suggest", { params: { q: query, limit }, signal });
}
