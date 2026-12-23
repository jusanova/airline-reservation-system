import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";

import { getAvailableDates } from "../api/flights";
import AirportAutocomplete from "../components/AirportAutocomplete";
import DatePicker from "../components/DatePicker";
import SiteHeader from "../components/SiteHeader";
import { toIsoDate } from "../utils/dates";
import layout from "./styles/PageLayout.module.css";
import styles from "./styles/FlightSearchPage.module.css";

/**
 * Days with flights from `origin` to `destination` (IATA codes).
 * Returns { dates: Set<"yyyy-MM-dd"> | null, loading }. `dates` is null when the
 * route is unknown (airports not picked) or the lookup failed: then any future day is allowed.
 */
function useRouteDates(origin, destination) {
  const key = origin && destination ? `${origin}-${destination}` : null;
  const [result, setResult] = useState({ key: null, dates: null });

  useEffect(() => {
    if (!key) return;
    const controller = new AbortController();
    getAvailableDates(origin, destination, controller.signal)
      .then((res) => setResult({ key, dates: new Set(res.data) }))
      .catch((err) => {
        if (err.name !== "CanceledError") setResult({ key, dates: null });
      });
    return () => controller.abort();
  }, [key, origin, destination]);

  if (!key) return { dates: null, loading: false };
  if (result.key !== key) return { dates: null, loading: true };
  return { dates: result.dates, loading: false };
}

const FEATURES = [
  { icon: "⌕", title: "Smart airport search", text: "Start typing a city or code and pick from live suggestions." },
  { icon: "▦", title: "Only real flight dates", text: "The calendar highlights the days your route actually flies." },
  { icon: "✓", title: "Book in minutes", text: "Add passengers, review the total and confirm in one place." },
];

function FlightSearchPage() {
  const navigate = useNavigate();

  const [tripType, setTripType] = useState("ONE_WAY");
  const [origin, setOrigin] = useState("");
  const [destination, setDestination] = useState("");
  const [originAirport, setOriginAirport] = useState(null);
  const [destinationAirport, setDestinationAirport] = useState(null);
  const [departureDate, setDepartureDate] = useState("");
  const [returnDate, setReturnDate] = useState("");
  const [error, setError] = useState("");

  const today = toIsoDate(new Date());
  const isRoundTrip = tripType === "ROUND_TRIP";

  const outbound = useRouteDates(originAirport?.iata, destinationAirport?.iata);
  const inbound = useRouteDates(
    isRoundTrip ? destinationAirport?.iata : null,
    isRoundTrip ? originAirport?.iata : null
  );

  // A picked date stays only while it is still valid for the current route/departure
  const departure =
    departureDate >= today && (!outbound.dates || outbound.dates.has(departureDate))
      ? departureDate
      : "";
  const returnMin = departure || today;
  const ret =
    returnDate >= returnMin && (!inbound.dates || inbound.dates.has(returnDate)) ? returnDate : "";

  const swapAirports = () => {
    setOrigin(destination);
    setDestination(origin);
    setOriginAirport(destinationAirport);
    setDestinationAirport(originAirport);
  };

  const handleSearch = (e) => {
    e.preventDefault();
    if (!origin.trim() || !destination.trim()) {
      setError("Please choose where you fly from and to.");
      return;
    }
    if (!departure) {
      setError("Please choose a departure date.");
      return;
    }
    if (isRoundTrip && !ret) {
      setError("Please choose a return date.");
      return;
    }
    setError("");

    navigate("/flights", {
      state: {
        tripType,
        // Prefer the IATA code of a picked suggestion; fall back to free text (city/country/code)
        origin: originAirport?.iata ?? origin.trim().toUpperCase(),
        destination: destinationAirport?.iata ?? destination.trim().toUpperCase(),
        originLabel: origin.trim(),
        destinationLabel: destination.trim(),
        departureDate: departure,
        returnDate: isRoundTrip ? ret : "",
      },
    });
  };

  return (
    <div className={layout.page}>
      <SiteHeader />

      <section className={styles.hero}>
        <div className={`${layout.container} ${styles.heroInner}`}>
          <div className={styles.heroText}>
            <span className={styles.eyebrow}>Flights worldwide</span>
            <h1>Book your next flight</h1>
            <p>Fast search, clear prices, simple booking.</p>
          </div>

          <form className={styles.searchCard} onSubmit={handleSearch} noValidate>
            <div className={styles.tripType} role="radiogroup" aria-label="Trip type">
              {[
                ["ONE_WAY", "One-way"],
                ["ROUND_TRIP", "Round-trip"],
              ].map(([type, text]) => (
                <button
                  key={type}
                  type="button"
                  role="radio"
                  aria-checked={tripType === type}
                  className={`${styles.tripOption} ${tripType === type ? styles.tripOptionActive : ""}`}
                  onClick={() => setTripType(type)}
                >
                  {text}
                </button>
              ))}
            </div>

            <div className={`${styles.formRow} ${isRoundTrip ? styles.formRowRound : ""}`}>
              <div className={styles.route}>
                <AirportAutocomplete
                  label="From"
                  placeholder="City or airport"
                  value={origin}
                  onChange={setOrigin}
                  onSelect={setOriginAirport}
                />

                <button
                  type="button"
                  className={styles.swapBtn}
                  onClick={swapAirports}
                  aria-label="Swap origin and destination"
                  title="Swap"
                >
                  ⇄
                </button>

                <AirportAutocomplete
                  label="To"
                  placeholder="City or airport"
                  value={destination}
                  onChange={setDestination}
                  onSelect={setDestinationAirport}
                />
              </div>

              <DatePicker
                label="Departure"
                placeholder="Add date"
                value={departure}
                onChange={setDepartureDate}
                minDate={today}
                availableDates={outbound.dates}
                loading={outbound.loading}
              />

              {isRoundTrip && (
                <DatePicker
                  label="Return"
                  placeholder="Add date"
                  value={ret}
                  onChange={setReturnDate}
                  minDate={returnMin}
                  availableDates={inbound.dates}
                  loading={inbound.loading}
                  align="right"
                />
              )}

              <button type="submit" className={styles.searchBtn}>
                Search
              </button>
            </div>

            {error && (
              <p className={styles.error} role="alert">
                {error}
              </p>
            )}
          </form>
        </div>
      </section>

      <section className={`${layout.container} ${styles.features}`}>
        {FEATURES.map((f) => (
          <div key={f.title} className={styles.feature}>
            <span className={styles.featureIcon} aria-hidden="true">
              {f.icon}
            </span>
            <div>
              <h3>{f.title}</h3>
              <p>{f.text}</p>
            </div>
          </div>
        ))}
      </section>
    </div>
  );
}

export default FlightSearchPage;
