import { useState } from "react";
import { useNavigate } from "react-router-dom";

import layout from "./styles/PageLayout.module.css";
import styles from "./styles/FlightSearchPage.module.css";

function FlightSearchPage() {
  const navigate = useNavigate();

  const [tripType, setTripType] = useState("ONE_WAY");
  const [origin, setOrigin] = useState("");
  const [destination, setDestination] = useState("");
  const [departureDate, setDepartureDate] = useState("");
  const [returnDate, setReturnDate] = useState("");

  const handleSearch = () => {
    navigate("/flights", {
      state: {
        tripType,
        origin: origin.trim().toUpperCase(),
        destination: destination.trim().toUpperCase(),
        departureDate,
        returnDate,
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
        <div className={`${styles.heroGrid} ${layout.container}`}>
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
                  checked={tripType === "ROUND_TRIP"}
                  onChange={() => setTripType("ROUND_TRIP")}
                />
                Round-trip
              </label>
            </div>

            <div className={styles.formGrid}>
              <div className={styles.field}>
                <label>From</label>
                <input value={origin} onChange={(e) => setOrigin(e.target.value)} />
              </div>

              <div className={styles.field}>
                <label>To</label>
                <input value={destination} onChange={(e) => setDestination(e.target.value)} />
              </div>

              <div className={styles.field}>
                <label>Departure</label>
                <input
                  type="date"
                  value={departureDate}
                  onChange={(e) => setDepartureDate(e.target.value)}
                />
              </div>

              {tripType === "ROUND_TRIP" && (
                <div className={styles.field}>
                  <label>Return</label>
                  <input
                    type="date"
                    value={returnDate}
                    onChange={(e) => setReturnDate(e.target.value)}
                  />
                </div>
              )}
            </div>

            <button className={styles.searchBtn} onClick={handleSearch}>
              Search flights
            </button>
          </div>
        </div>
      </section>
    </div>
  );
}

export default FlightSearchPage;