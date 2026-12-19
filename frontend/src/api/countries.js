import http from "./http";

export function getCountries() {
  return http.get("/countries");
}
