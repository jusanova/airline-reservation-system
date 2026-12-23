/** Local date -> "yyyy-MM-dd" (no UTC shift, unlike toISOString). */
export function toIsoDate(date) {
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, "0");
  const d = String(date.getDate()).padStart(2, "0");
  return `${y}-${m}-${d}`;
}

/** "yyyy-MM-dd" -> local Date at midnight. */
export function fromIsoDate(iso) {
  const [y, m, d] = iso.split("-").map(Number);
  return new Date(y, m - 1, d);
}

/** "yyyy-MM-dd" -> "Tue, 5 Jan 2027". */
export function formatLongDate(iso) {
  if (!iso) return "";
  return fromIsoDate(iso).toLocaleDateString(undefined, {
    weekday: "short",
    day: "numeric",
    month: "short",
    year: "numeric",
  });
}

/** "2027-01-05T07:15:00" -> "07:15". */
export function formatTime(isoDateTime) {
  return isoDateTime ? isoDateTime.slice(11, 16) : "";
}

/** "2027-01-05T07:15:00" -> "Tue, 5 Jan". */
export function formatShortDate(isoDateTime) {
  if (!isoDateTime) return "";
  return fromIsoDate(isoDateTime.slice(0, 10)).toLocaleDateString(undefined, {
    weekday: "short",
    day: "numeric",
    month: "short",
  });
}

/** Number of calendar days the arrival is after the departure (for "+1"). */
export function dayOffset(fromIso, toIso) {
  if (!fromIso || !toIso) return 0;
  return Math.round((fromIsoDate(toIso.slice(0, 10)) - fromIsoDate(fromIso.slice(0, 10))) / 86400000);
}
