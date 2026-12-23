import { useEffect, useMemo, useState } from "react";
import { Link, useParams, useSearchParams } from "react-router-dom";

import { getBookingById, addItemToBooking } from "../api/bookings";
import { getPassengers, createPassenger } from "../api/passengers";
import { initiatePayment } from "../api/payments";
import { getCountries } from "../api/countries";
import SiteHeader from "../components/SiteHeader";
import { toIsoDate } from "../utils/dates";
import { formatPrice } from "../utils/money";

import layout from "./styles/PageLayout.module.css";
import styles from "./styles/BookingPage.module.css";

const EMPTY_FORM = {
  firstname: "",
  lastname: "",
  dateOfBirth: "",
  gender: "",
  countryId: "",
  passportNumber: "",
  documentExpDate: "",
};

const GENDERS = [
  ["MALE", "Male"],
  ["FEMALE", "Female"],
  ["NONE", "Prefer not to say"],
];

const STATUS_STYLE = {
  PENDING: "statusPending",
  CONFIRMED: "statusConfirmed",
  COMPLETED: "statusConfirmed",
  CANCELED: "statusCanceled",
};

/** Message from the API error body if it has one, otherwise the fallback. */
function apiMessage(err, fallback) {
  const data = err?.response?.data;
  if (typeof data === "string" && data.trim()) return data;
  return data?.message || data?.error || fallback;
}

function initials(p) {
  return `${p.firstname?.[0] ?? ""}${p.lastname?.[0] ?? ""}`.toUpperCase();
}

function BookingPage() {
  const { bookingId } = useParams();
  const [searchParams] = useSearchParams();

  /* =========================
     URL params (one-way / round-trip)
     ========================= */

  const oneWayFlightId = useMemo(() => {
    const v = searchParams.get("flightId");
    return v ? Number(v) : null;
  }, [searchParams]);

  const outboundFlightId = useMemo(() => {
    const v = searchParams.get("outboundFlightId");
    return v ? Number(v) : null;
  }, [searchParams]);

  const returnFlightId = useMemo(() => {
    const v = searchParams.get("returnFlightId");
    return v ? Number(v) : null;
  }, [searchParams]);

  const isRoundTrip = Boolean(outboundFlightId && returnFlightId);

  const activeFlightIds = useMemo(() => {
    if (isRoundTrip) return [outboundFlightId, returnFlightId];
    if (oneWayFlightId) return [oneWayFlightId];
    return [];
  }, [isRoundTrip, outboundFlightId, returnFlightId, oneWayFlightId]);

  /* =========================
     State
     ========================= */

  const [booking, setBooking] = useState(null);
  const [availablePassengers, setAvailablePassengers] = useState([]);
  const [countries, setCountries] = useState([]);
  const [selectedPassengerId, setSelectedPassengerId] = useState(null);

  const [loading, setLoading] = useState(true);
  const [busyAdd, setBusyAdd] = useState(false);
  const [busyCreate, setBusyCreate] = useState(false);
  const [busyPay, setBusyPay] = useState(false);

  const [loadError, setLoadError] = useState(null);
  const [actionError, setActionError] = useState(null);
  const [success, setSuccess] = useState(null);

  const [form, setForm] = useState(EMPTY_FORM);
  const today = toIsoDate(new Date());

  /* =========================
     Effects
     ========================= */

  useEffect(() => {
    loadInitialData();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [bookingId]);

  const loadInitialData = async () => {
    setLoading(true);
    setLoadError(null);

    try {
      const [bookingRes, passengersRes, countriesRes] = await Promise.all([
        getBookingById(bookingId),
        getPassengers(),
        getCountries(),
      ]);

      setBooking(bookingRes.data);
      setAvailablePassengers(passengersRes.data);
      setCountries(countriesRes.data);
    } catch {
      setLoadError("We couldn't load this booking.");
    } finally {
      setLoading(false);
    }
  };

  const refreshBooking = async () => {
    const res = await getBookingById(bookingId);
    setBooking(res.data);
  };

  /* =========================
     Helpers
     ========================= */

  const formatDate = (iso) => {
    if (!iso) return null;
    const [y, m, d] = iso.split("-");
    return `${d}/${m}/${y}`;
  };

  const setField = (name) => (e) => setForm((f) => ({ ...f, [name]: e.target.value }));

  const flash = (message) => {
    setActionError(null);
    setSuccess(message);
  };

  /* =========================
     Actions
     ========================= */

  const handleCreatePassenger = async (e) => {
    e.preventDefault();
    setActionError(null);
    setSuccess(null);
    setBusyCreate(true);

    try {
      const res = await createPassenger({
        firstname: form.firstname.trim(),
        lastname: form.lastname.trim(),
        dateOfBirth: formatDate(form.dateOfBirth),
        gender: form.gender,
        countryId: Number(form.countryId),
        passportNumber: form.passportNumber.trim(),
        documentExpDate: formatDate(form.documentExpDate),
      });

      setAvailablePassengers((prev) => [res.data, ...prev]);
      setSelectedPassengerId(res.data.id);
      setForm(EMPTY_FORM);
      flash(`${res.data.firstname} ${res.data.lastname} saved. Add them to the booking above.`);
    } catch (err) {
      setActionError(apiMessage(err, "Couldn't save the passenger. Please check the details."));
    } finally {
      setBusyCreate(false);
    }
  };

  const handleAddPassengerToFlight = async () => {
    if (!selectedPassengerId || !activeFlightIds.length) return;

    setBusyAdd(true);
    setSuccess(null);
    setActionError(null);

    try {
      for (const fid of activeFlightIds) {
        await addItemToBooking(bookingId, {
          flightId: fid,
          passengerId: selectedPassengerId,
          currency: "EUR",
        });
      }

      setAvailablePassengers((prev) => prev.filter((p) => p.id !== selectedPassengerId));
      setSelectedPassengerId(null);

      await refreshBooking();

      flash(
        isRoundTrip
          ? "Passenger added to outbound and return flights."
          : "Passenger added to the flight."
      );
    } catch (err) {
      setActionError(apiMessage(err, "Couldn't add the passenger to the flight."));
    } finally {
      setBusyAdd(false);
    }
  };

  const handlePayment = async () => {
    setBusyPay(true);
    setSuccess(null);
    setActionError(null);

    try {
      await initiatePayment(bookingId, {
        provider: "STRIPE",
        paymentMethodToken: "test-token",
        currency: "EUR",
      });

      await refreshBooking();
      flash("Payment successful. Your booking is confirmed.");
    } catch (err) {
      setActionError(apiMessage(err, "Payment failed. Please try again."));
    } finally {
      setBusyPay(false);
    }
  };

  /* =========================
     Render
     ========================= */

  if (loading || loadError) {
    return (
      <div className={layout.page}>
        <SiteHeader />
        <div className={layout.state}>
          {loading ? (
            <>
              <div className={layout.spinner} />
              Loading booking…
            </>
          ) : (
            <>
              <p>{loadError}</p>
              <Link to="/">Back to search</Link>
            </>
          )}
        </div>
      </div>
    );
  }

  const items = booking.items ?? [];
  const isPending = booking.status === "PENDING";
  const statusClass = styles[STATUS_STYLE[booking.status]] ?? styles.statusPending;
  const shortRef = String(booking.id).slice(0, 8).toUpperCase();

  return (
    <div className={layout.page}>
      <SiteHeader />

      {/* HERO */}
      <section className={styles.hero}>
        <div className={layout.container}>
          <div className={styles.heroBadges}>
            <span className={`${styles.status} ${statusClass}`}>{booking.status}</span>
            <span className={styles.heroBadge}>{isRoundTrip ? "Round-trip" : "One-way"}</span>
          </div>
          <h1 className={styles.heroTitle}>
            {isPending ? "Complete your booking" : "Your booking"}
          </h1>
          <p className={styles.heroMeta} title={booking.id}>
            Booking reference <strong>{shortRef}</strong>
          </p>
        </div>
      </section>

      {/* CONTENT */}
      <main className={`${layout.container} ${styles.layout}`}>
        <div className={styles.mainCol}>
          {actionError && (
            <div className={`${styles.banner} ${styles.bannerError}`} role="alert">
              {actionError}
            </div>
          )}
          {success && (
            <div className={`${styles.banner} ${styles.bannerSuccess}`} role="status">
              {success}
            </div>
          )}

          {/* PASSENGERS */}
          {isPending && (
            <section className={styles.card}>
              <div className={styles.cardHeader}>
                <span className={styles.step}>1</span>
                <div>
                  <h2>Who's flying?</h2>
                  <p>
                    Pick a saved passenger and add them to{" "}
                    {isRoundTrip ? "both flights" : "the flight"}.
                  </p>
                </div>
              </div>

              {availablePassengers.length === 0 ? (
                <p className={styles.muted}>No saved passengers yet. Add one below.</p>
              ) : (
                <div className={styles.passengerList} role="listbox" aria-label="Saved passengers">
                  {availablePassengers.map((p) => {
                    const active = p.id === selectedPassengerId;
                    return (
                      <button
                        type="button"
                        key={p.id}
                        role="option"
                        aria-selected={active}
                        className={`${styles.passengerItem} ${active ? styles.passengerItemActive : ""}`}
                        onClick={() => setSelectedPassengerId(active ? null : p.id)}
                      >
                        <span className={styles.avatar}>{initials(p)}</span>
                        <span className={styles.passengerName}>
                          {p.firstname} {p.lastname}
                        </span>
                        {active && <span className={styles.check}>✓</span>}
                      </button>
                    );
                  })}
                </div>
              )}

              <button
                type="button"
                className={styles.primaryBtn}
                disabled={!selectedPassengerId || busyAdd}
                onClick={handleAddPassengerToFlight}
              >
                {busyAdd
                  ? "Adding…"
                  : isRoundTrip
                  ? "Add to outbound + return"
                  : "Add to flight"}
              </button>
            </section>
          )}

          {/* NEW PASSENGER */}
          {isPending && (
            <form className={styles.card} onSubmit={handleCreatePassenger}>
              <div className={styles.cardHeader}>
                <span className={styles.step}>+</span>
                <div>
                  <h2>New passenger</h2>
                  <p>Enter details exactly as they appear in the travel document.</p>
                </div>
              </div>

              <div className={styles.formGrid}>
                <label className={styles.field}>
                  <span>First name</span>
                  <input value={form.firstname} onChange={setField("firstname")} required />
                </label>
                <label className={styles.field}>
                  <span>Last name</span>
                  <input value={form.lastname} onChange={setField("lastname")} required />
                </label>
                <label className={styles.field}>
                  <span>Date of birth</span>
                  <input
                    type="date"
                    max={today}
                    value={form.dateOfBirth}
                    onChange={setField("dateOfBirth")}
                    required
                  />
                </label>
                <label className={styles.field}>
                  <span>Gender</span>
                  <select value={form.gender} onChange={setField("gender")} required>
                    <option value="">Select</option>
                    {GENDERS.map(([value, text]) => (
                      <option key={value} value={value}>
                        {text}
                      </option>
                    ))}
                  </select>
                </label>
                <label className={styles.field}>
                  <span>Nationality</span>
                  <select value={form.countryId} onChange={setField("countryId")} required>
                    <option value="">Select country</option>
                    {countries.map((c) => (
                      <option key={c.id} value={c.id}>
                        {c.name}
                      </option>
                    ))}
                  </select>
                </label>
                <label className={styles.field}>
                  <span>Passport number</span>
                  <input
                    value={form.passportNumber}
                    onChange={setField("passportNumber")}
                    required
                  />
                </label>
                <label className={styles.field}>
                  <span>Document expiry date</span>
                  <input
                    type="date"
                    min={today}
                    value={form.documentExpDate}
                    onChange={setField("documentExpDate")}
                    required
                  />
                </label>
              </div>

              <button type="submit" className={styles.secondaryBtn} disabled={busyCreate}>
                {busyCreate ? "Saving…" : "Save passenger"}
              </button>
            </form>
          )}

          {!isPending && (
            <section className={`${styles.card} ${styles.confirmed}`}>
              <span className={styles.confirmedIcon} aria-hidden="true">✓</span>
              <h2>You're all set</h2>
              <p>Booking {shortRef} is {booking.status.toLowerCase()}.</p>
              <Link to="/" className={styles.secondaryBtn}>
                Search another flight
              </Link>
            </section>
          )}
        </div>

        {/* SUMMARY */}
        <aside className={styles.sideCol}>
          <section className={`${styles.card} ${styles.summary}`}>
            <h2>Booking summary</h2>

            {items.length === 0 ? (
              <p className={styles.muted}>No passengers added yet.</p>
            ) : (
              <ul className={styles.items}>
                {items.map((item, i) => (
                  <li key={item.ticketNumber ?? `${item.flightNumber}-${i}`} className={styles.item}>
                    <div>
                      <span className={styles.itemName}>
                        {item.firstname} {item.lastname}
                      </span>
                      <span className={styles.itemFlight}>Flight {item.flightNumber}</span>
                    </div>
                    <span className={styles.itemPrice}>{formatPrice(item.price, item.currency)}</span>
                  </li>
                ))}
              </ul>
            )}

            <div className={styles.totalRow}>
              <span>Total</span>
              <span className={styles.total}>{formatPrice(booking.total ?? 0)}</span>
            </div>

            {isPending && (
              <button
                type="button"
                className={styles.payBtn}
                disabled={items.length === 0 || busyPay}
                onClick={handlePayment}
              >
                {busyPay ? "Processing…" : "Pay & confirm booking"}
              </button>
            )}
            {isPending && <p className={styles.secureNote}>🔒 Payment is processed securely</p>}
          </section>
        </aside>
      </main>
    </div>
  );
}

export default BookingPage;
