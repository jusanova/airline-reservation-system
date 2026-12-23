/** 175 -> "€175.00" (EUR is the only currency the API uses today). */
export function formatPrice(amount, currency = "EUR") {
  const value = Number(amount);
  if (!Number.isFinite(value)) return "";
  return new Intl.NumberFormat(undefined, { style: "currency", currency }).format(value);
}
