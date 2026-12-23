import { useEffect, useRef, useState } from "react";

import { fromIsoDate, toIsoDate } from "../utils/dates";
import styles from "./DatePicker.module.css";

const WEEKDAYS = ["Mo", "Tu", "We", "Th", "Fr", "Sa", "Su"];

function formatDisplay(iso) {
  return fromIsoDate(iso).toLocaleDateString(undefined, {
    weekday: "short",
    day: "numeric",
    month: "short",
  });
}

/** Days of the month view, padded with nulls so the first row starts on Monday. */
function buildMonth(year, month) {
  const first = new Date(year, month, 1);
  const offset = (first.getDay() + 6) % 7;
  const daysInMonth = new Date(year, month + 1, 0).getDate();
  const cells = Array(offset).fill(null);
  for (let d = 1; d <= daysInMonth; d++) cells.push(new Date(year, month, d));
  return cells;
}

/**
 * Calendar popover.
 * - minDate: "yyyy-MM-dd"; earlier days are disabled
 * - availableDates: Set of "yyyy-MM-dd" or null; when a Set, only those days are selectable
 * - align: "left" | "right" edge the popover is anchored to
 */
function DatePicker({
  label,
  value,
  onChange,
  minDate,
  availableDates,
  loading,
  placeholder,
  align = "left",
}) {
  const [open, setOpen] = useState(false);
  const [view, setView] = useState(() => new Date());
  const wrapperRef = useRef(null);

  useEffect(() => {
    if (!open) return;
    const handleClick = (e) => {
      if (wrapperRef.current && !wrapperRef.current.contains(e.target)) setOpen(false);
    };
    const handleKey = (e) => {
      if (e.key === "Escape") setOpen(false);
    };
    document.addEventListener("mousedown", handleClick);
    document.addEventListener("keydown", handleKey);
    return () => {
      document.removeEventListener("mousedown", handleClick);
      document.removeEventListener("keydown", handleKey);
    };
  }, [open]);

  const isSelectable = (iso) =>
    (!minDate || iso >= minDate) && (!availableDates || availableDates.has(iso));

  const toggleCalendar = () => {
    if (!open) {
      // Start on the selected month, else on the first bookable month
      let start = value || minDate || toIsoDate(new Date());
      if (!value && availableDates) {
        const first = [...availableDates].sort().find((d) => !minDate || d >= minDate);
        if (first) start = first;
      }
      const d = fromIsoDate(start);
      setView(new Date(d.getFullYear(), d.getMonth(), 1));
    }
    setOpen((o) => !o);
  };

  const year = view.getFullYear();
  const month = view.getMonth();
  const monthPrefix = `${year}-${String(month + 1).padStart(2, "0")}`;
  const minMonth = minDate ? minDate.slice(0, 7) : null;
  const canGoBack = !minMonth || monthPrefix > minMonth;
  const todayIso = toIsoDate(new Date());

  const bookable = availableDates ? [...availableDates].filter(isSelectable) : null;
  const hasFlightsThisMonth = !bookable || bookable.some((d) => d.startsWith(monthPrefix));

  let footer = "";
  if (loading) footer = "Loading flight dates…";
  else if (bookable && bookable.length === 0) footer = "No upcoming flights on this route";
  else if (bookable) footer = hasFlightsThisMonth ? "Highlighted days have flights" : "No flights this month";

  return (
    <div className={styles.wrapper} ref={wrapperRef}>
      <button
        type="button"
        className={`${styles.trigger} ${open ? styles.triggerOpen : ""}`}
        onClick={toggleCalendar}
        aria-haspopup="dialog"
        aria-expanded={open}
      >
        <span className={styles.label}>{label}</span>
        <span className={value ? styles.value : styles.placeholder}>
          {value ? formatDisplay(value) : placeholder}
        </span>
        {loading && <span className={styles.loadingDot} aria-hidden="true" />}
      </button>

      {open && (
        <div
          className={`${styles.popover} ${align === "right" ? styles.popoverRight : ""}`}
          role="dialog"
          aria-label={label}
        >
          <div className={styles.header}>
            <button
              type="button"
              className={styles.nav}
              disabled={!canGoBack}
              onClick={() => setView(new Date(year, month - 1, 1))}
              aria-label="Previous month"
            >
              ‹
            </button>
            <span className={styles.monthLabel}>
              {view.toLocaleDateString(undefined, { month: "long", year: "numeric" })}
            </span>
            <button
              type="button"
              className={styles.nav}
              onClick={() => setView(new Date(year, month + 1, 1))}
              aria-label="Next month"
            >
              ›
            </button>
          </div>

          <div className={styles.grid}>
            {WEEKDAYS.map((w) => (
              <span key={w} className={styles.weekday}>
                {w}
              </span>
            ))}
            {buildMonth(year, month).map((day, i) => {
              if (!day) return <span key={`pad-${i}`} />;
              const iso = toIsoDate(day);
              const selectable = isSelectable(iso);
              const classes = [
                styles.day,
                availableDates && selectable ? styles.hasFlight : "",
                iso === value ? styles.selected : "",
                iso === todayIso ? styles.today : "",
              ].join(" ");
              return (
                <button
                  type="button"
                  key={iso}
                  className={classes}
                  disabled={!selectable}
                  onClick={() => {
                    onChange(iso);
                    setOpen(false);
                  }}
                >
                  {day.getDate()}
                </button>
              );
            })}
          </div>

          <div className={styles.footer}>{footer}</div>
        </div>
      )}
    </div>
  );
}

export default DatePicker;
