import { useEffect, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";

import { searchOneWay, searchRoundTrip } from "../api/flights";
import { createBooking } from "../api/bookings";

import layout from "./styles/PageLayout.module.css";
import styles from "./styles/FlightResultPage.module.css";

function FlightResultPage() {
  const { state } = useLocation();
  const navigate = useNavigate();

  const [results, setResults] = useState(null);
  const [error, setError] = useState(null);

  const [selectedOutboundId, setSelectedOutboundId] = useState(null);
  const [selectedReturnId, setSelectedReturnId] = useState(null);

  useEffect(() => {
    if (!state) {
      navigate("/");
      return;
    }

    const toYYMMDD = (isoDate) => {
      if (!isoDate) return null;
      const [y, m, d] = isoDate.split("-");
      return `${y.slice(2)}${m}${d}`;
    };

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
        setError("Flight search failed.");
      }
    };

    loadFlights();
  }, [state, navigate]);

  const startOneWayBooking = async (flightId) => {
    const bookingRes = await createBooking();
    navigate(`/bookings/${bookingRes.data.id}?flightId=${flightId}`);
  };

  const startRoundTripBooking = async () => {
    const bookingRes = await createBooking();
    navigate(
      `/bookings/${bookingRes.data.id}?outboundFlightId=${selectedOutboundId}&returnFlightId=${selectedReturnId}`
    );
  };

  return (
    <div className={layout.page}>
      {/* HEADER */}
      <header className={`${layout.header} ${layout.container}`}>
        <span className={layout.logo}>✈ Flyghting</span>
      </header>

      {/* CONTENT */}
      <section className={`${styles.results} ${layout.container}`}>
        <h2>Available flights</h2>

        {error && <p>{error}</p>}
        {!results && !error && <p>Loading flights...</p>}

        {results?.type === "ONE_WAY" && (
          <div className={styles.resultsList}>
            {results.data.flights.map((f) => (
              <div key={f.id} className={styles.flightCard}>
                <div>
                  <strong>{f.flightNumber}</strong>
                  <div>{f.departureTime} → {f.arrivalTime}</div>
                  <div>
                    {f.originAirportCode} → {f.destinationAirportCode}
                  </div>
                </div>

                <div className={styles.flightRight}>
                  <div className={styles.price}>{f.price} EUR</div>
                  <button
                    className={styles.selectBtn}
                    onClick={() => startOneWayBooking(f.id)}
                  >
                    Select
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}

        {results?.type === "ROUND_TRIP" && (
          <>
            <div className={styles.roundTripGrid}>
              {/* OUTBOUND */}
              <div>
                <h3>Outbound</h3>
                {results.data.outbound.map((f) => (
                  <div key={f.id} className={styles.flightCard}>
                    <div>
                      <strong>{f.flightNumber}</strong>
                      <div>{f.departureTime} → {f.arrivalTime}</div>
                      <div>
                        {f.originAirportCode} → {f.destinationAirportCode}
                      </div>
                    </div>

                    <div className={styles.flightRight}>
                      <div className={styles.price}>{f.price} EUR</div>
                      <button
                        className={styles.selectBtn}
                        onClick={() => setSelectedOutboundId(f.id)}
                      >
                        {selectedOutboundId === f.id ? "Selected" : "Select"}
                      </button>
                    </div>
                  </div>
                ))}
              </div>

              {/* RETURN */}
              <div>
                <h3>Return</h3>
                {results.data.inbound.map((f) => (
                  <div key={f.id} className={styles.flightCard}>
                    <div>
                      <strong>{f.flightNumber}</strong>
                      <div>{f.departureTime} → {f.arrivalTime}</div>
                      <div>
                        {f.originAirportCode} → {f.destinationAirportCode}
                      </div>
                    </div>

                    <div className={styles.flightRight}>
                      <div className={styles.price}>{f.price} EUR</div>
                      <button
                        className={styles.selectBtn}
                        disabled={!selectedOutboundId}
                        onClick={() => setSelectedReturnId(f.id)}
                      >
                        {selectedReturnId === f.id ? "Selected" : "Select"}
                      </button>
                    </div>
                  </div>
                ))}
              </div>
            </div>

            {selectedOutboundId && selectedReturnId && (
              <div style={{ textAlign: "center", marginTop: 24 }}>
                <button
                  className={styles.selectBtn}
                  onClick={startRoundTripBooking}
                >
                  Continue to booking
                </button>
              </div>
            )}
          </>
        )}
      </section>
    </div>
  );
}

export default FlightResultPage;
