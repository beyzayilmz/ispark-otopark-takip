import { Link } from 'react-router-dom';
import './Logo.css';

// Minimal asma köprü simgesi: İstanbul'u (Boğaz köprüleri) temsil ediyor.
function BridgeIcon() {
  return (
    <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor"
         strokeWidth="1.6" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
      <path d="M7 3.5V20M17 3.5V20" />
      <path d="M1.5 15.5h21" />
      <path d="M1.5 14C4.5 11.5 6 8 7 4.5" />
      <path d="M7 4.5Q12 18.5 17 4.5" />
      <path d="M17 4.5c1 3.5 2.5 7 5.5 9.5" />
      <path d="M9.5 9.3v6.2M12 11.5v4M14.5 9.3v6.2" strokeWidth="1.1" />
    </svg>
  );
}

export default function Logo({ to = '/harita' }) {
  return (
    <Link to={to} className="logo" aria-label="otoparkIst ana sayfa">
      <span className="logo__mark"><BridgeIcon /></span>
      <span className="logo__text">
        otopark<span className="logo__accent">Ist</span>
      </span>
    </Link>
  );
}
