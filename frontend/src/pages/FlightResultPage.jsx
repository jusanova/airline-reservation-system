import { useEffect, useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";

import { searchOneWay, searchRoundTrip } from "../api/flights";
import { createBooking } from "../api/bookings";
import FlightCard from "../components/FlightCard";
import SiteHeader from "../components/SiteHeader";
import { formatLongDate } from "../utils/dates";
import { formatPrice } from "../utils/money";

import layout from "./styles/PageLayout.module.css";
import styles from "./styles/FlightResultPage.module.css";

const toYYMMDD = (isoDate) => {
  if (!isoDate) return null;
  const [y, m, d] = isoDate.split("-");
  return `${y.slice(2)}${m}${d}`;
};

function FlightSection({ title, subtitle, flights, selectedId, onSelect, busyId, actionLabel }) {
  return (
    <section className={styles.section}>
      <div className={styles.sectionHeader}>
        <h2>{title}</h2>
        <span className={styles.sectionMeta}>
          {subtitle} · {flights.length} {flights.length === 1 ? "flight" : "flights"}
        </span>
      </div>

      {flights.length === 0 ? (
        <div className={styles.empty}>
          <span className={styles.emptyIcon} aria-hidden="true">✈</span>
          <p>No flights on this day.</p>
          <Link to="/">Try another date</Link>
        </div>
      ) : (
        <div className={styles.list}>
          {flights.map((f) => (
            <FlightCard
              key={f.id}
              flight={f}
              selected={selectedId === f.id}
              busy={busyId === f.id}
              actionLabel={actionLabel}
              onAction={() => onSelect(f)}
            />
          ))}
        </div>
      )}
    </section>
  );
}

function FlightResultPage() {
  const { state } = useLocation();
  const navigate = useNavigate();

  const [results, setResults] = useState(null);
  const [error, setError] = useState(null);
  const [bookingError, setBookingError] = useState(null);
  const [busyId, setBusyId] = useState(null);

  const [selectedOutbound, setSelectedOutbound] = useState(null);
  const [selectedReturn, setSelectedReturn] = useState(null);

  useEffect(() => {
    if (!state) {
      navigate("/");
      return;
    }

    const loadFlights = async () => {
      try {
        if (state.tripType === "ONE_WAY") {
          const res = await searchOneWay(
            state.origin,
            state.destination,
            toYYMMDD(state.departureDate)
          );
          setResults({ type: "ONE_WAY", data: res.data });
        } else {
          const res = await searchRoundTrip(
            state.origin,
            state.destination,
            toYYMMDD(state.departureDate),
            toYYMMDD(state.returnDate)
          );
          setResults({ type: "ROUND_TRIP", data: res.data });
        }
      } catch {
        setError("Flight search failed. Please try again.");
      }
    };

    loadFlights();
  }, [state, navigate]);

  const startOneWayBooking = async (flight) => {
    setBusyId(flight.id);
    setBookingError(null);
    try {
      const bookingRes = await createBooking();
      navigate(`/bookings/${bookingRes.data.id}?flightId=${flight.id}`);
    } catch {
      setBookingError("Could not start the booking. Please try again.");
      setBusyId(null);
    }
  };

  const startRoundTripBooking = async () => {
    setBusyId("round-trip");
    setBookingError(null);
    try {
      const bookingRes = await createBooking();
      navigate(
        `/bookings/${bookingRes.data.id}?outboundFlightId=${selectedOutbound.id}&returnFlightId=${selectedReturn.id}`
      );
    } catch {
      setBookingError("Could not start the booking. Please try again.");
      setBusyId(null);
    }
  };

  if (!state) return null;

  const isRoundTrip = state.tripType === "ROUND_TRIP";
  const fromLabel = state.originLabel || state.origin;
  const toLabel = state.destinationLabel || state.destination;
  const roundTripTotal =
    selectedOutbound && selectedReturn
      ? Number(selectedOutbound.price) + Number(selectedReturn.price)
      : null;

  return (
    <div className={layout.page}>
      <SiteHeader />

      {/* SEARCH SUMMARY */}
      <section className={styles.summaryBand}>
        <div className={`${layout.container} ${styles.summary}`}>
          <div>
            <span className={styles.tripBadge}>{isRoundTrip ? "Round-trip" : "One-way"}</span>
            <h1 className={styles.route}>
              {fromLabel} <span className={styles.arrow}>{isRoundTrip ? "⇄" : "→"}</span> {toLabel}
            </h1>
            <p className={styles.dates}>
              {formatLongDate(state.departureDate)}
              {isRoundTrip && ` – ${formatLongDate(state.returnDate)}`}
            </p>
          </div>
          <Link to="/" className={styles.modifyBtn}>
            Modify search
          </Link>
        </div>
      </section>

      <main className={`${layout.container} ${styles.content} ${isRoundTrip ? styles.withBar : ""}`}>
        {bookingError && (
          <p className={styles.alert} role="alert">
            {bookingError}
          </p>
        )}

        {error && (
          <div className={styles.empty}>
            <span className={styles.emptyIcon} aria-hidden="true">!</span>
            <p>{error}</p>
            <Link to="/">Back to search</Link>
          </div>
        )}

        {!results && !error && (
          <div className={layout.state}>
            <div className={layout.spinner} />
            Searching flights…
          </div>
        )}

        {results?.type === "ONE_WAY" && (
          <FlightSection
            title="Choose your flight"
            subtitle={formatLongDate(state.departureDate)}
            flights={results.data.flights}
            busyId={busyId}
            actionLabel="Book"
            onSelect={startOneWayBooking}
          />
        )}

        {results?.type === "ROUND_TRIP" && (
          <>
            <FlightSection
              title="1. Outbound flight"
              subtitle={formatLongDate(state.departureDate)}
              flights={results.data.outbound}
              selectedId={selectedOutbound?.id}
              onSelect={setSelectedOutbound}
            />
            <FlightSection
              title="2. Return flight"
              subtitle={formatLongDate(state.returnDate)}
              flights={results.data.inbound}
              selectedId={selectedReturn?.id}
              onSelect={setSelectedReturn}
            />
          </>
        )}
      </main>

      {/* STICKY CHECKOUT BAR (round-trip) */}
      {results?.type === "ROUND_TRIP" && (
        <div className={styles.bar}>
          <div className={`${layout.container} ${styles.barInner}`}>
            <div className={styles.barInfo}>
              <span className={styles.barLabel}>
                {roundTripTotal !== null
                  ? "Total per person"
                  : !selectedOutbound
                  ? "Select an outbound flight"
                  : "Now select a return flight"}
              </span>
              {roundTripTotal !== null && (
                <span className={styles.barTotal}>{formatPrice(roundTripTotal)}</span>
              )}
            </div>
            <button
              type="button"
              className={styles.continueBtn}
              disabled={roundTripTotal === null || busyId === "round-trip"}
              onClick={startRoundTripBooking}
            >
              {busyId === "round-trip" ? "Please wait…" : "Continue to booking →"}
            </button>
          </div>
        </div>
      )}
    </div>
  );
}

export default FlightResultPage;
