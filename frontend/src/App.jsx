import { BrowserRouter, Routes, Route } from "react-router-dom";

import FlightSearchPage from "./pages/FlightSearchPage";
import FlightResultPage from "./pages/FlightResultPage";
import BookingPage from "./pages/BookingPage";

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<FlightSearchPage />} />
        <Route path="/flights" element={<FlightResultPage />} />
        <Route path="/bookings/:bookingId" element={<BookingPage />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;

