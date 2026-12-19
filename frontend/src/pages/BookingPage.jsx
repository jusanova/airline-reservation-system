import { useEffect, useMemo, useState } from "react";
import { useParams, useSearchParams } from "react-router-dom";

import { getBookingById, addItemToBooking } from "../api/bookings";
import { getPassengers, createPassenger } from "../api/passengers";
import { initiatePayment } from "../api/payments";
import { getCountries } from "../api/countries";

import styles from "./styles/BookingPage.module.css";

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
  const [busyPay, setBusyPay] = useState(false);

  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(null);

  const [form, setForm] = useState({
    firstname: "",
    lastname: "",
    dateOfBirth: "",
    gender: "",
    countryId: "",
    passportNumber: "",
    documentExpDate: ""
  });

  /* =========================
     Effects
     ========================= */

  useEffect(() => {
    loadInitialData();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [bookingId]);

  const loadInitialData = async () => {
    setLoading(true);
    setError(null);

    try {
      const [bookingRes, passengersRes, countriesRes] = await Promise.all([
        getBookingById(bookingId),
        getPassengers(),
        getCountries()
      ]);

      setBooking(bookingRes.data);
      setAvailablePassengers(passengersRes.data);
      setCountries(countriesRes.data);
    } catch {
      setError("Failed to load booking data.");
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

  const resetForm = () => {
    setForm({
      firstname: "",
      lastname: "",
      dateOfBirth: "",
      gender: "",
      countryId: "",
      passportNumber: "",
      documentExpDate: ""
    });
  };

  /* =========================
     Actions
     ========================= */

  const handleCreatePassenger = async () => {
    setError(null);
    setSuccess(null);

    try {
      const res = await createPassenger({
        firstname: form.firstname.trim(),
        lastname: form.lastname.trim(),
        dateOfBirth: formatDate(form.dateOfBirth),
        gender: form.gender.trim(),
        countryId: Number(form.countryId),
        passportNumber: form.passportNumber.trim(),
        documentExpDate: formatDate(form.documentExpDate)
      });

      setAvailablePassengers((prev) => [res.data, ...prev]);
      setSelectedPassengerId(res.data.id);
      setSuccess("Passenger created.");
      resetForm();
    } catch {
      alert("Failed to create passenger.");
    }
  };

  const handleAddPassengerToFlight = async () => {
    if (!selectedPassengerId) return;
    if (!activeFlightIds.length) return;

    setBusyAdd(true);
    setSuccess(null);

    try {
      for (const fid of activeFlightIds) {
        await addItemToBooking(bookingId, {
          flightId: fid,
          passengerId: selectedPassengerId,
          currency: "EUR"
        });
      }

      setAvailablePassengers((prev) =>
        prev.filter((p) => p.id !== selectedPassengerId)
      );
      setSelectedPassengerId(null);

      await refreshBooking();

      setSuccess(
        isRoundTrip
          ? "Passenger added to outbound and return flights."
          : "Passenger added to flight."
      );
    } catch {
      alert("Failed to add passenger to flight.");
    } finally {
      setBusyAdd(false);
    }
  };

  const handlePayment = async () => {
    setBusyPay(true);
    setSuccess(null);

    try {
      await initiatePayment(bookingId, {
        provider: "STRIPE",
        paymentMethodToken: "test-token",
        currency: "EUR"
      });

      await refreshBooking();
      setSuccess("Payment successful. Booking confirmed.");
    } catch {
      alert("Payment failed.");
    } finally {
      setBusyPay(false);
    }
  };

  /* =========================
     Render
     ========================= */

  if (loading) return <p className={styles.page}>Loading booking…</p>;
  if (error) return <p className={styles.page}>{error}</p>;

  return (
    <div className={styles.page}>
      {/* HEADER */}
      <header className={styles.header}>
        <div className={styles.container}>
          <span className={styles.logo}>✈ Flyghting</span>
        </div>
      </header>

      {/* HERO */}
      <section className={styles.hero}>
        <div className={styles.container}>
          <h1 className={styles.heroTitle}>Booking</h1>
          <div className={styles.heroMeta}>
            ID: {booking.id} · Status: {booking.status} ·{" "}
            {isRoundTrip ? "Round-trip" : "One-way"}
          </div>
        </div>
      </section>

      {/* CONTENT */}
      <main className={styles.container}>
        <div className={styles.content}>
          {/* PASSENGERS */}
          <div className={styles.card}>
            <h3>Passengers</h3>

            <div className={styles.passengerList}>
              {availablePassengers.map((p) => (
                <div
                  key={p.id}
                  className={
                    p.id === selectedPassengerId
                      ? `${styles.passengerItem} ${styles.passengerItemActive}`
                      : styles.passengerItem
                  }
                  onClick={() => setSelectedPassengerId(p.id)}
                >
                  {p.firstname} {p.lastname}
                </div>
              ))}
            </div>

            <button
              className={styles.secondaryBtn}
              disabled={!selectedPassengerId || busyAdd}
              onClick={handleAddPassengerToFlight}
            >
              {busyAdd
                ? "Adding…"
                : isRoundTrip
                ? "Add passenger to outbound + return"
                : "Add passenger to flight"}
            </button>
          </div>

          {/* ADD PASSENGER */}
          <div className={styles.card}>
            <h3>Add passenger</h3>

            <div className={styles.formGrid}>
              <input
                placeholder="Firstname"
                value={form.firstname}
                onChange={(e) =>
                  setForm({ ...form, firstname: e.target.value })
                }
              />
              <input
                placeholder="Lastname"
                value={form.lastname}
                onChange={(e) =>
                  setForm({ ...form, lastname: e.target.value })
                }
              />
             <div className={styles.field}>
               <label>Date of birth</label>
               <input
                 type="date"
                 value={form.dateOfBirth}
                 onChange={(e) =>
                   setForm({ ...form, dateOfBirth: e.target.value })
                 }
               />
             </div>
              <input
                placeholder="Gender"
                value={form.gender}
                onChange={(e) =>
                  setForm({ ...form, gender: e.target.value })
                }
              />
              <select
                value={form.countryId}
                onChange={(e) =>
                  setForm({ ...form, countryId: e.target.value })
                }
              >
                <option value="">Select country</option>
                {countries.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.name}
                  </option>
                ))}
              </select>
              <input
                placeholder="Passport number"
                value={form.passportNumber}
                onChange={(e) =>
                  setForm({ ...form, passportNumber: e.target.value })
                }
              />
             <div className={styles.field}>
               <label>Document expiry date</label>
               <input
                 type="date"
                 value={form.documentExpDate}
                 onChange={(e) =>
                   setForm({ ...form, documentExpDate: e.target.value })
                 }
               />
             </div>
            </div>

            <button className={styles.primaryBtn} onClick={handleCreatePassenger}>
              Create Passenger
            </button>
          </div>

          {/* SUMMARY */}
          <div className={styles.card}>
            <h3>Booking summary</h3>

            {booking.items?.length === 0 ? (
              <p>No items yet.</p>
            ) : (
              <>
                <table className={styles.table}>
                  <thead>
                    <tr>
                      <th>Passenger</th>
                      <th>Flight</th>
                      <th>Price</th>
                    </tr>
                  </thead>
                  <tbody>
                    {booking.items.map((item) => (
                      <tr key={`${item.flightId}-${item.passengerId}`}>
                        <td>
                          {item.firstname} {item.lastname}
                        </td>
                        <td>{item.flightNumber}</td>
                        <td>
                          {item.price} {item.currency}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>

                <div className={styles.totalRow}>
                  Total: {booking.total} EUR
                </div>
              </>
            )}

            {booking.items?.length > 0 && booking.status === "PENDING" && (
              <button
                className={styles.primaryBtn}
                disabled={busyPay}
                onClick={handlePayment}
              >
                {busyPay ? "Processing…" : "Pay & Confirm Booking"}
              </button>
            )}

            {success && <div className={styles.success}>{success}</div>}
          </div>
        </div>
      </main>
    </div>
  );
}

export default BookingPage;
