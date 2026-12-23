import { dayOffset, formatShortDate, formatTime } from "../utils/dates";
import { formatPrice } from "../utils/money";
import styles from "./FlightCard.module.css";

/**
 * Ticket-style flight row. Times are local to each airport.
 * `selected` highlights the card; `actionLabel` / `onAction` drive the button.
 */
function FlightCard({ flight, selected = false, actionLabel = "Select", onAction, busy = false }) {
  const offset = dayOffset(flight.departureTime, flight.arrivalTime);

  return (
    <article className={`${styles.card} ${selected ? styles.selected : ""}`}>
      <div className={styles.airline}>
        <span className={styles.airlineBadge} aria-hidden="true">
          {flight.airlineCode}
        </span>
        <div className={styles.airlineText}>
          <span className={styles.airlineName}>{flight.airlineName}</span>
          <span className={styles.flightNumber}>{flight.flightNumber}</span>
        </div>
      </div>

      <div className={styles.timeline}>
        <div className={styles.point}>
          <span className={styles.time}>{formatTime(flight.departureTime)}</span>
          <span className={styles.code}>{flight.originAirportCode}</span>
          <span className={styles.date}>{formatShortDate(flight.departureTime)}</span>
        </div>

        <div className={styles.path}>
          <span className={styles.line} aria-hidden="true">
            <span className={styles.plane}>✈</span>
          </span>
          <span className={flight.direct ? styles.direct : styles.stops}>
            {flight.direct ? "Direct" : "With stops"}
          </span>
        </div>

        <div className={`${styles.point} ${styles.pointEnd}`}>
          <span className={styles.time}>
            {formatTime(flight.arrivalTime)}
            {offset > 0 && <sup className={styles.offset}>+{offset}</sup>}
          </span>
          <span className={styles.code}>{flight.destinationAirportCode}</span>
          <span className={styles.date}>{formatShortDate(flight.arrivalTime)}</span>
        </div>
      </div>

      <div className={styles.priceCol}>
        <span className={styles.priceLabel}>per person</span>
        <span className={styles.price}>{formatPrice(flight.price)}</span>
        {flight.availableSeats != null && flight.availableSeats <= 9 && (
          <span className={styles.seatsLeft}>
            {flight.availableSeats === 1 ? "Last seat!" : `Only ${flight.availableSeats} seats left`}
          </span>
        )}
        <button
          type="button"
          className={`${styles.action} ${selected ? styles.actionSelected : ""}`}
          onClick={onAction}
          disabled={busy}
          aria-pressed={selected}
        >
          {busy ? "Please wait…" : selected ? "✓ Selected" : actionLabel}
        </button>
      </div>
    </article>
  );
}

export default FlightCard;
