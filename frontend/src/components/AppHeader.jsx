import { Link, NavLink } from 'react-router-dom';
import Logo from './Logo';
import './AppHeader.css';

const NAV_ITEMS = [
  { to: '/harita', label: 'Harita' },
  { to: '/rezervasyonlarim', label: 'Rezervasyonlarım' },
  { to: '/araclarim', label: 'Araçlarım' },
  { to: '/favorilerim', label: 'Favorilerim' },
  { to: '/abonelik', label: 'Abonelik' },
];

export default function AppHeader() {
  return (
    <header className="app-header">
      <div className="app-header__left">
        <Logo />
        <nav aria-label="Ana menü" className="app-nav">
          {NAV_ITEMS.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              className={({ isActive }) => 'app-nav__link' + (isActive ? ' is-active' : '')}
            >
              {item.label}
            </NavLink>
          ))}
        </nav>
      </div>

      {/* 3. parçada: giriş yapılmışsa kullanıcı adı ve "Çıkış" gelecek */}
      <Link to="/giris" className="btn btn-outline">Giriş yap</Link>
    </header>
  );
}
