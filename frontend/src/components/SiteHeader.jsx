import { Link } from "react-router-dom";

import layout from "../pages/styles/PageLayout.module.css";

function SiteHeader() {
  return (
    <header className={layout.header}>
      <div className={`${layout.container} ${layout.headerInner}`}>
        <Link to="/" className={layout.logo}>
          <span className={layout.logoMark} aria-hidden="true">✈</span>
          Flyghting
        </Link>
        <nav className={layout.nav}>
          <Link to="/" className={layout.navLink}>
            Search flights
          </Link>
        </nav>
      </div>
    </header>
  );
}

export default SiteHeader;
