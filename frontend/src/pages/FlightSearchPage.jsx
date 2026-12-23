import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";

import { getAvailableDates } from "../api/flights";
import AirportAutocomplete from "../components/AirportAutocomplete";
import DatePicker from "../components/DatePicker";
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

  const handleSearch = () => {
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
        departureDate: departure,
        returnDate: isRoundTrip ? ret : "",
      },
    });
  };

  return (
    <div className={layout.page}>
      {/* HEADER */}
      <header className={`${layout.header} ${layout.container}`}>
        <span className={layout.logo}>✈ Flyghting</span>
      </header>

      {/* SEARCH SECTION */}
      <section className={styles.hero}>
        <div className={styles.heroInner}>
          <div className={styles.heroText}>
            <h1>Book your next flight</h1>
            <p>Fast search, clear prices, simple booking.</p>
          </div>

          <div className={styles.searchCard}>
            <div className={styles.tripType}>
              <label>
                <input
                  type="radio"
                  checked={tripType === "ONE_WAY"}
                  onChange={() => setTripType("ONE_WAY")}
                />
                One-way
              </label>

              <label>
                <input
                  type="radio"
                  checked={isRoundTrip}
                  onChange={() => setTripType("ROUND_TRIP")}
                />
                Round-trip
              </label>
            </div>

            <div className={styles.formGrid}>
              <div className={styles.field}>
                <AirportAutocomplete
                  label="From"
                  placeholder="City or airport"
                  value={origin}
                  onChange={setOrigin}
                  onSelect={setOriginAirport}
                />
              </div>

              <div className={styles.field}>
                <AirportAutocomplete
                  label="To"
                  placeholder="City or airport"
                  value={destination}
                  onChange={setDestination}
                  onSelect={setDestinationAirport}
                />
              </div>

              <div className={styles.field}>
                <DatePicker
                  label="Departure"
                  placeholder="Select date"
                  value={departure}
                  onChange={setDepartureDate}
                  minDate={today}
                  availableDates={outbound.dates}
                  loading={outbound.loading}
                />
              </div>

              {isRoundTrip && (
                <div className={styles.field}>
                  <DatePicker
                    label="Return"
                    placeholder="Select date"
                    value={ret}
                    onChange={setReturnDate}
                    minDate={returnMin}
                    availableDates={inbound.dates}
                    loading={inbound.loading}
                  />
                </div>
              )}
            </div>

            <button className={styles.searchBtn} onClick={handleSearch}>
              Search flights
            </button>

            {error && <p className={styles.error}>{error}</p>}
          </div>
        </div>
      </section>
    </div>
  );
}

export default FlightSearchPage;
