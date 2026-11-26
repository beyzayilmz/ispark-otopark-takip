import { Link, NavLink } from 'react-router-dom';
import Logo from './Logo';
import UserMenu from './UserMenu';
import { isLoggedIn } from '../utils/auth';
import './AppHeader.css';

const NAV_ITEMS = [
    { to: '/harita', label: 'Harita', auth: false },
    { to: '/rezervasyonlarim', label: 'Rezervasyonlarım', auth: true },
    { to: '/araclarim', label: 'Araçlarım', auth: true },
    { to: '/favorilerim', label: 'Favorilerim', auth: true },
    { to: '/abonelik', label: 'Abonelik', auth: true },
];

export default function AppHeader() {
    const loggedIn = isLoggedIn();
    // Giriş yoksa sadece herkese açık linkler
    const items = NAV_ITEMS.filter((item) => loggedIn || !item.auth);

    return (
        <header className="app-header">
            <div className="app-header__left">
                <Logo />
                <nav aria-label="Ana menü" className="app-nav">
                    {items.map((item) => (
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

            {loggedIn ? <UserMenu /> : <Link to="/giris" className="btn btn-outline">Giriş yap</Link>}
        </header>
    );
}